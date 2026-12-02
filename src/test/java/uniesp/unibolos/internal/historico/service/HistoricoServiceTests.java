package uniesp.unibolos.internal.historico.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import uniesp.unibolos.internal.encomenda.repository.EncomendaRepository;
import uniesp.unibolos.internal.historico.dto.HistoricoResponse;
import uniesp.unibolos.internal.historico.entity.HistoricoEntity;
import uniesp.unibolos.internal.historico.entity.TipoOperacaoHistorico;
import uniesp.unibolos.internal.historico.mapper.HistoricoMapper;
import uniesp.unibolos.internal.historico.repository.HistoricoRepository;
import uniesp.unibolos.shared.exception.RecursoNaoEncontradoException;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HistoricoServiceTests {

    @Mock private HistoricoRepository historicoRepository;
    @Mock private EncomendaRepository encomendaRepository;
    @Mock private HistoricoMapper historicoMapper;
    @InjectMocks private HistoricoService historicoService;

    @Test
    void deveListarHistoricoDaEncomendaExistente() {
        HistoricoEntity historico = new HistoricoEntity(TipoOperacaoHistorico.CRIACAO,
                null, "SOLICITADA", "Encomenda criada");
        HistoricoResponse response = new HistoricoResponse(1L, 10L, TipoOperacaoHistorico.CRIACAO,
                null, "SOLICITADA", LocalDateTime.now(), "Encomenda criada", 2L);
        when(encomendaRepository.existsById(10L)).thenReturn(true);
        when(historicoRepository.buscarPorEncomenda(10L, PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(historico), PageRequest.of(0, 10), 1));
        when(historicoMapper.converterParaResponse(historico)).thenReturn(response);

        var page = historicoService.listarPorEncomenda(10L, PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent()).containsExactly(response);
        verify(historicoMapper).converterParaResponse(historico);
    }

    @Test
    void deveRetornar404DeDominioQuandoEncomendaNaoExiste() {
        when(encomendaRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> historicoService.listarPorEncomenda(99L, PageRequest.of(0, 10)))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Encomenda");
    }
}
