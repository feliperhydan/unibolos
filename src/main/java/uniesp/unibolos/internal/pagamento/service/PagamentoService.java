package uniesp.unibolos.internal.pagamento.service;

import uniesp.unibolos.internal.encomenda.entity.EncomendaEntity;
import uniesp.unibolos.internal.encomenda.repository.EncomendaRepository;
import uniesp.unibolos.internal.pagamento.dto.PagamentoResponse;
import uniesp.unibolos.internal.pagamento.dto.AtualizarPagamentoRequest;
import uniesp.unibolos.internal.pagamento.dto.ResumoPagamentosEncomendaResponse;
import uniesp.unibolos.internal.pagamento.dto.RegistrarPagamentoRequest;
import uniesp.unibolos.internal.pagamento.entity.PagamentoEntity;
import uniesp.unibolos.internal.pagamento.mapper.PagamentoMapper;
import uniesp.unibolos.internal.pagamento.repository.PagamentoRepository;
import uniesp.unibolos.shared.exception.RecursoNaoEncontradoException;
import uniesp.unibolos.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final EncomendaRepository encomendaRepository;

    @Transactional
    public PagamentoResponse registrar(RegistrarPagamentoRequest request) {
        EncomendaEntity encomenda = encomendaRepository.buscarPorIdComBloqueio(request.id_encomenda())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Encomenda", request.id_encomenda()));

        validarLimite(encomenda, request.valor(), null);

        PagamentoEntity pagamento = PagamentoMapper.paraEntidade(request);
        encomenda.associarPagamento(pagamento);
        pagamentoRepository.save(pagamento);

        return PagamentoMapper.paraResposta(pagamento);
    }

    @Transactional
    public PagamentoResponse atualizar(Long id, AtualizarPagamentoRequest request) {
        PagamentoEntity pagamentoExistente = pagamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento", id));
        Long idEncomenda = pagamentoExistente.getEncomenda().getId_encomenda();
        EncomendaEntity encomenda = encomendaRepository.buscarPorIdComBloqueio(idEncomenda)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Encomenda", idEncomenda));
        PagamentoEntity pagamento = pagamentoRepository.buscarPorIdComBloqueio(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento", id));

        pagamento.validarAtivo();
        validarLimite(encomenda, request.valor(), pagamento.getValor());
        pagamento.corrigir(request.valor(), request.formaPagamento());
        return PagamentoMapper.paraResposta(pagamento);
    }

    @Transactional
    public PagamentoResponse estornar(Long id) {
        PagamentoEntity pagamentoExistente = pagamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento", id));
        Long idEncomenda = pagamentoExistente.getEncomenda().getId_encomenda();
        encomendaRepository.buscarPorIdComBloqueio(idEncomenda)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Encomenda", idEncomenda));
        PagamentoEntity pagamento = pagamentoRepository.buscarPorIdComBloqueio(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento", id));

        pagamento.validarAtivo();
        pagamento.estornar();
        return PagamentoMapper.paraResposta(pagamento);
    }

    @Transactional(readOnly = true)
    public PagamentoResponse buscarPorId(Long id) {
        PagamentoEntity pagamento = pagamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento", id));
        return PagamentoMapper.paraResposta(pagamento);
    }

    @Transactional(readOnly = true)
    public Page<PagamentoResponse> listarTodos(Pageable pageable) {
        return pagamentoRepository.findAll(pageable).map(PagamentoMapper::paraResposta);
    }

    @Transactional(readOnly = true)
    public Page<PagamentoResponse> listarPorEncomenda(Long idEncomenda, Pageable pageable) {
        if (!encomendaRepository.existsById(idEncomenda)) {
            throw new RecursoNaoEncontradoException("Encomenda", idEncomenda);
        }
        return pagamentoRepository.listarPorEncomenda(idEncomenda, pageable)
                .map(PagamentoMapper::paraResposta);
    }

    @Transactional(readOnly = true)
    public ResumoPagamentosEncomendaResponse resumoPorEncomenda(Long idEncomenda) {
        EncomendaEntity encomenda = encomendaRepository.findById(idEncomenda)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Encomenda", idEncomenda));
        BigDecimal totalPago = pagamentoRepository.somarPagamentosAtivosPorEncomenda(idEncomenda);
        BigDecimal saldoPendente = encomenda.getValorTotal().subtract(totalPago);
        ResumoPagamentosEncomendaResponse.Situacao statusPagamento = totalPago.signum() == 0
                ? ResumoPagamentosEncomendaResponse.Situacao.PENDENTE
                : saldoPendente.signum() == 0
                        ? ResumoPagamentosEncomendaResponse.Situacao.PAGO
                        : ResumoPagamentosEncomendaResponse.Situacao.PARCIAL;

        return new ResumoPagamentosEncomendaResponse(
                idEncomenda,
                encomenda.getValorTotal(),
                totalPago,
                saldoPendente,
                statusPagamento
        );
    }

    private void validarLimite(EncomendaEntity encomenda, BigDecimal novoValor, BigDecimal valorAtual) {
        BigDecimal totalPago = pagamentoRepository
                .somarPagamentosAtivosPorEncomenda(encomenda.getId_encomenda());
        BigDecimal totalProjetado = valorAtual == null
                ? totalPago.add(novoValor)
                : totalPago.subtract(valorAtual).add(novoValor);

        if (totalProjetado.compareTo(encomenda.getValorTotal()) > 0) {
            throw new RegraNegocioException(
                    "O total dos pagamentos não pode ultrapassar o valor total da encomenda.");
        }
    }

}
