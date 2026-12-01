package uniesp.unibolos.internal.pagamento.service;

import uniesp.unibolos.internal.encomenda.entity.EncomendaEntity;
import uniesp.unibolos.internal.encomenda.repository.EncomendaRepository;
import uniesp.unibolos.internal.pagamento.dto.PagamentoResponse;
import uniesp.unibolos.internal.pagamento.dto.RegistrarPagamentoRequest;
import uniesp.unibolos.internal.pagamento.entity.PagamentoEntity;
import uniesp.unibolos.internal.pagamento.mapper.PagamentoMapper;
import uniesp.unibolos.internal.pagamento.repository.PagamentoRepository;
import uniesp.unibolos.shared.exception.RecursoNaoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final EncomendaRepository encomendaRepository;

    @Transactional
    public PagamentoResponse registrar(RegistrarPagamentoRequest request) {
        EncomendaEntity encomenda = encomendaRepository.findById(request.id_encomenda())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Encomenda", request.id_encomenda()));

        PagamentoEntity pagamento = PagamentoMapper.paraEntidade(request);
        encomenda.associarPagamento(pagamento);
        pagamentoRepository.save(pagamento);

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
}
