package uniesp.unibolos.internal.encomenda.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uniesp.unibolos.internal.cliente.entity.ClienteEntity;
import uniesp.unibolos.internal.cliente.repository.ClienteRepository;
import uniesp.unibolos.internal.encomenda.dto.*;
import uniesp.unibolos.internal.encomenda.entity.EncomendaEntity;
import uniesp.unibolos.internal.encomenda.entity.StatusEncomenda;
import uniesp.unibolos.internal.encomenda.mapper.EncomendaMapper;
import uniesp.unibolos.internal.encomenda.repository.EncomendaRepository;
import uniesp.unibolos.internal.encomenda.specification.EncomendaSpecs;
import uniesp.unibolos.internal.funcionario.entity.FuncionarioEntity;
import uniesp.unibolos.internal.funcionario.repository.FuncionarioRepository;
import uniesp.unibolos.internal.historico.entity.TipoOperacaoHistorico;
import uniesp.unibolos.internal.historico.service.HistoricoService;
import uniesp.unibolos.internal.pagamento.repository.PagamentoRepository;
import uniesp.unibolos.shared.exception.RegraNegocioException;
import uniesp.unibolos.shared.exception.RecursoNaoEncontradoException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class EncomendaService {

    private static final int TAMANHO_MAXIMO_OBSERVACAO_HISTORICO = 1000;

    private final EncomendaRepository encomendaRepository;
    private final ClienteRepository clienteRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final PagamentoRepository pagamentoRepository;
    private final EncomendaValidacaoService validacaoService;
    private final EncomendaMapper encomendaMapper;
    private final HistoricoService historicoService;

    @Transactional
    public EncomendaResumoResponse criarEncomenda(CriarEncomendaRequest request) {
        ClienteEntity cliente = clienteRepository.findById(request.id_cliente())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", request.id_cliente()));
        if (!cliente.isAtivo()) {
            throw new RegraNegocioException("Cliente inativo não pode ser associado a uma nova encomenda.");
        }
        FuncionarioEntity funcionario = buscarFuncionario(request.id_funcionario());

        EncomendaEntity encomenda = new EncomendaEntity(
                request.descricao(), request.quantidade(), request.valorTotal(),
                request.dataEntrega(), StatusEncomenda.SOLICITADA, request.observacoes());
        encomenda.associarCliente(cliente);
        encomenda.associarFuncionario(funcionario);
        encomendaRepository.save(encomenda);

        historicoService.registrar(encomenda, funcionario, TipoOperacaoHistorico.CRIACAO,
                null, encomenda.getStatus().name(), "Encomenda criada");

        return encomendaMapper.converterParaResponse(encomenda);
    }

    @Transactional(readOnly = true)
    public EncomendaResumoResponse buscarEncomendaPorId(Long id) {
        return encomendaMapper.converterParaResponse(buscarPorId(id));
    }

    @Transactional(readOnly = true)
    public Page<EncomendaResumoResponse> listar(EncomendaFiltro filtro, Pageable pageable) {
        validarPeriodo(filtro);
        return encomendaRepository.findAll(EncomendaSpecs.comFiltro(filtro), pageable)
                .map(encomendaMapper::converterParaResponse);
    }

    @Transactional
    public EncomendaResumoResponse atualizarEncomenda(Long id, AtualizarEncomendaRequest request) {
        EncomendaEntity encomenda = buscarPorIdComBloqueio(id);
        validacaoService.validarEncomendaNaoFinalizada(encomenda);
        FuncionarioEntity responsavel = buscarFuncionario(request.id_funcionario());

        if (pagamentoRepository.somarPagamentosAtivosPorEncomenda(id)
                .compareTo(request.valorTotal()) > 0) {
            throw new RegraNegocioException(
                    "O valor da encomenda não pode ser menor que o total já pago.");
        }

        String observacao = montarObservacaoEdicao(encomenda, request);
        String statusAtual = encomenda.getStatus().name();

        encomenda.alterarDados(request.descricao(), request.quantidade(), request.valorTotal(),
                request.dataEntrega(), request.observacoes());

        historicoService.registrar(encomenda, responsavel, TipoOperacaoHistorico.EDICAO,
                statusAtual, statusAtual, observacao);

        return encomendaMapper.converterParaResponse(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse atualizarStatus(Long id, AtualizarStatusEncomendaRequest request) {
        EncomendaEntity encomenda = buscarPorIdComBloqueio(id);
        validacaoService.validarEncomendaNaoFinalizada(encomenda);

        StatusEncomenda statusAnterior = encomenda.getStatus();
        StatusEncomenda novoStatus = request.status();
        validacaoService.validarTransicao(statusAnterior, novoStatus);
        if (novoStatus == StatusEncomenda.ENTREGUE) {
            validarPagamentoIntegral(encomenda);
        }
        FuncionarioEntity responsavel = buscarFuncionario(request.id_funcionario());

        encomenda.alterarStatus(novoStatus);
        TipoOperacaoHistorico tipo = novoStatus == StatusEncomenda.CANCELADA
                ? TipoOperacaoHistorico.CANCELAMENTO : TipoOperacaoHistorico.MUDANCA_STATUS;

        historicoService.registrar(encomenda, responsavel, tipo,
                statusAnterior.name(), novoStatus.name(), request.motivo());

        return encomendaMapper.converterParaResponse(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse cancelarEncomenda(Long id, CancelarEncomendaRequest request) {
        EncomendaEntity encomenda = buscarPorIdComBloqueio(id);
        validacaoService.validarEncomendaNaoFinalizada(encomenda);

        StatusEncomenda statusAnterior = encomenda.getStatus();
        FuncionarioEntity responsavel = buscarFuncionario(request.id_funcionario());
        encomenda.cancelar();

        historicoService.registrar(encomenda, responsavel, TipoOperacaoHistorico.CANCELAMENTO,
                statusAnterior.name(), StatusEncomenda.CANCELADA.name(), request.motivo());

        return encomendaMapper.converterParaResponse(encomenda);
    }

    @Transactional(readOnly = true)
    public Page<EncomendaResumoResponse> listarAtrasadas(Pageable pageable) {
        return encomendaRepository.findByDataEntregaBeforeAndStatusNotIn(
                        LocalDate.now(), List.of(StatusEncomenda.ENTREGUE, StatusEncomenda.CANCELADA), pageable)
                .map(encomendaMapper::converterParaResponse);
    }

    private EncomendaEntity buscarPorId(Long id) {
        return encomendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Encomenda", id));
    }

    private EncomendaEntity buscarPorIdComBloqueio(Long id) {
        return encomendaRepository.buscarPorIdComBloqueio(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Encomenda", id));
    }

    private FuncionarioEntity buscarFuncionario(Long id) {
        return funcionarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário", id));
    }

    private void validarPagamentoIntegral(EncomendaEntity encomenda) {
        BigDecimal totalPago = pagamentoRepository.somarPagamentosAtivosPorEncomenda(
                encomenda.getId_encomenda());
        if (totalPago.compareTo(encomenda.getValorTotal()) < 0) {
            BigDecimal saldoPendente = encomenda.getValorTotal().subtract(totalPago);
            throw new RegraNegocioException(
                    "A encomenda só pode ser entregue após a quitação integral. Saldo pendente: "
                            + saldoPendente + ".");
        }
    }

    private void validarPeriodo(EncomendaFiltro filtro) {
        if (filtro.dataInicio() != null && filtro.dataFim() != null
                && filtro.dataInicio().isAfter(filtro.dataFim())) {
            throw new RegraNegocioException(
                    "A data inicial não pode ser posterior à data final.");
        }
        if (filtro.idCliente() != null && filtro.idCliente() <= 0) {
            throw new RegraNegocioException("O identificador do cliente deve ser positivo.");
        }
    }

    private String montarObservacaoEdicao(EncomendaEntity atual, AtualizarEncomendaRequest novo) {
        List<String> alteracoes = new ArrayList<>();
        if (!Objects.equals(atual.getDescricao(), novo.descricao())) alteracoes.add("descricao");
        if (atual.getQuantidade() != novo.quantidade()) {
            alteracoes.add("quantidade (" + atual.getQuantidade() + " -> " + novo.quantidade() + ")");
        }
        if (atual.getValorTotal().compareTo(novo.valorTotal()) != 0) {
            alteracoes.add("valorTotal (" + atual.getValorTotal() + " -> " + novo.valorTotal() + ")");
        }
        if (!Objects.equals(atual.getDataEntrega(), novo.dataEntrega())) {
            alteracoes.add("dataEntrega (" + atual.getDataEntrega() + " -> " + novo.dataEntrega() + ")");
        }
        if (!Objects.equals(atual.getObservacoes(), novo.observacoes())) alteracoes.add("observacoes");

        String resumo = alteracoes.isEmpty()
                ? "Nenhum campo alterado"
                : "Campos alterados: " + String.join(", ", alteracoes);
        if (novo.motivo() == null || novo.motivo().isBlank()) {
            return limitarObservacao(resumo);
        }

        String motivo = novo.motivo().trim();
        if (motivo.length() >= TAMANHO_MAXIMO_OBSERVACAO_HISTORICO) {
            return motivo;
        }
        String sufixo = ". Motivo: " + motivo;
        if (sufixo.length() >= TAMANHO_MAXIMO_OBSERVACAO_HISTORICO) {
            return motivo;
        }
        int tamanhoResumo = TAMANHO_MAXIMO_OBSERVACAO_HISTORICO - sufixo.length();
        return limitarObservacao(resumo.substring(0, Math.min(resumo.length(), tamanhoResumo)) + sufixo);
    }

    private String limitarObservacao(String observacao) {
        return observacao.length() <= TAMANHO_MAXIMO_OBSERVACAO_HISTORICO
                ? observacao : observacao.substring(0, TAMANHO_MAXIMO_OBSERVACAO_HISTORICO);
    }
}
