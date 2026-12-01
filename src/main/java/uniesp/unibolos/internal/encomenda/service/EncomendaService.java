
package uniesp.unibolos.internal.encomenda.service;

import uniesp.unibolos.internal.encomenda.dto.AtualizarEncomendaRequest;
import uniesp.unibolos.internal.encomenda.dto.AtualizarStatusEncomendaRequest;
import uniesp.unibolos.internal.encomenda.dto.CriarEncomendaRequest;
import uniesp.unibolos.internal.encomenda.dto.EncomendaResumoResponse;
import uniesp.unibolos.internal.encomenda.entity.EncomendaEntity;
import uniesp.unibolos.internal.encomenda.mapper.EncomendaMapper;
import uniesp.unibolos.internal.encomenda.repository.EncomendaRepository;
import uniesp.unibolos.internal.cliente.repository.ClienteRepository;
import uniesp.unibolos.internal.funcionario.repository.FuncionarioRepository;
import uniesp.unibolos.internal.pagamento.repository.PagamentoRepository;
import uniesp.unibolos.internal.cliente.entity.ClienteEntity;
import uniesp.unibolos.internal.funcionario.entity.FuncionarioEntity;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uniesp.unibolos.shared.exception.RegraNegocioException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EncomendaService {

    private final EncomendaRepository encomendaRepository;
    private final ClienteRepository clienteRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final PagamentoRepository pagamentoRepository;
    private final EncomendaValidacaoService validacaoService;
    private final EncomendaMapper encomendaMapper;

    @Transactional
    public EncomendaResumoResponse criarEncomenda(CriarEncomendaRequest request) {

        String status = validacaoService.validarStatus(request.status());

        ClienteEntity cliente = clienteRepository.findById(request.id_cliente())
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        FuncionarioEntity funcionario = funcionarioRepository.findById(request.id_funcionario())
                .orElseThrow(() -> new EntityNotFoundException("Funcionário não encontrado"));

        EncomendaEntity encomenda = new EncomendaEntity(
                request.descricao(),
                request.quantidade(),
                request.valorTotal(),
                request.dataEntrega(),
                status,
                request.observacoes()
        );

        encomenda.associarCliente(cliente);
        encomenda.associarFuncionario(funcionario);

        encomendaRepository.save(encomenda);

        return encomendaMapper.converterParaResponse(encomenda);
    }

    @Transactional(readOnly = true)
    public EncomendaResumoResponse buscarEncomendaPorId(Long id) {

        EncomendaEntity encomenda = buscarPorId(id);

        return encomendaMapper.converterParaResponse(encomenda);
    }

    @Transactional(readOnly = true)
    public Page<EncomendaResumoResponse> listarTodos(Pageable pageable) {

        return encomendaRepository.findAll(pageable)
                .map(encomendaMapper::converterParaResponse);
    }

    @Transactional
    public EncomendaResumoResponse atualizarEncomenda(
            Long id, AtualizarEncomendaRequest request) {

        EncomendaEntity encomenda = encomendaRepository.buscarPorIdComBloqueio(id)
                .orElseThrow(() -> new EntityNotFoundException("Encomenda não encontrada"));

        validacaoService.validarEncomendaNaoFinalizada(encomenda);

        if (pagamentoRepository.somarPagamentosAtivosPorEncomenda(id)
                .compareTo(request.valorTotal()) > 0) {
            throw new RegraNegocioException(
                    "O valor da encomenda não pode ser menor que o total já pago.");
        }

        encomenda.alterarDados(
                request.descricao(),
                request.quantidade(),
                request.valorTotal(),
                request.dataEntrega(),
                request.observacoes()
        );

        return encomendaMapper.converterParaResponse(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse atualizarStatus(
            Long id, AtualizarStatusEncomendaRequest request) {

        EncomendaEntity encomenda = buscarPorId(id);

        validacaoService.validarEncomendaNaoFinalizada(encomenda);

        String status = validacaoService.validarStatus(request.status());

        encomenda.alterarStatus(status);

        return encomendaMapper.converterParaResponse(encomenda);
    }

    @Transactional
    public EncomendaResumoResponse cancelarEncomenda(Long id) {

        EncomendaEntity encomenda = buscarPorId(id);

        validacaoService.validarEncomendaNaoFinalizada(encomenda);

        encomenda.cancelar();

        return encomendaMapper.converterParaResponse(encomenda);
    }

    @Transactional(readOnly = true)
    public Page<EncomendaResumoResponse> listarAtrasadas(Pageable pageable) {

        return encomendaRepository.findByDataEntregaBeforeAndStatusNotIn(
                LocalDate.now(),
                List.of("ENTREGUE", "CANCELADA"),
                pageable
        ).map(encomendaMapper::converterParaResponse);
    }

    private EncomendaEntity buscarPorId(Long id) {

        return encomendaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Encomenda não encontrada"));
    }
}
