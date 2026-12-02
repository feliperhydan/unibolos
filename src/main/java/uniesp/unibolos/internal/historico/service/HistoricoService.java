package uniesp.unibolos.internal.historico.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import uniesp.unibolos.internal.encomenda.entity.EncomendaEntity;
import uniesp.unibolos.internal.encomenda.repository.EncomendaRepository;
import uniesp.unibolos.internal.funcionario.entity.FuncionarioEntity;
import uniesp.unibolos.internal.historico.dto.HistoricoResponse;
import uniesp.unibolos.internal.historico.entity.HistoricoEntity;
import uniesp.unibolos.internal.historico.entity.TipoOperacaoHistorico;
import uniesp.unibolos.internal.historico.mapper.HistoricoMapper;
import uniesp.unibolos.internal.historico.repository.HistoricoRepository;
import uniesp.unibolos.shared.exception.RecursoNaoEncontradoException;

@Service
@RequiredArgsConstructor
public class HistoricoService {
    private final HistoricoRepository historicoRepository;
    private final EncomendaRepository encomendaRepository;
    private final HistoricoMapper historicoMapper;

    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(EncomendaEntity encomenda, FuncionarioEntity funcionario,
                          TipoOperacaoHistorico tipo, String statusAnterior,
                          String statusNovo, String observacao) {
        HistoricoEntity historico = new HistoricoEntity(tipo, statusAnterior, statusNovo, observacao);
        historico.associarEncomenda(encomenda);
        historico.associarFuncionario(funcionario);
        historicoRepository.save(historico);
    }

    @Transactional(readOnly = true)
    public Page<HistoricoResponse> listarPorEncomenda(Long idEncomenda, Pageable pageable) {
        if (!encomendaRepository.existsById(idEncomenda)) {
            throw new RecursoNaoEncontradoException("Encomenda", idEncomenda);
        }
        return historicoRepository.buscarPorEncomenda(idEncomenda, pageable)
                .map(historicoMapper::converterParaResponse);
    }
}
