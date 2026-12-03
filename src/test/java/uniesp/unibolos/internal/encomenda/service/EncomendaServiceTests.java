package uniesp.unibolos.internal.encomenda.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import uniesp.unibolos.internal.cliente.entity.ClienteEntity;
import uniesp.unibolos.internal.cliente.repository.ClienteRepository;
import uniesp.unibolos.internal.encomenda.dto.AtualizarEncomendaRequest;
import uniesp.unibolos.internal.encomenda.dto.AtualizarStatusEncomendaRequest;
import uniesp.unibolos.internal.encomenda.dto.CancelarEncomendaRequest;
import uniesp.unibolos.internal.encomenda.dto.CriarEncomendaRequest;
import uniesp.unibolos.internal.encomenda.dto.EncomendaResumoResponse;
import uniesp.unibolos.internal.encomenda.entity.EncomendaEntity;
import uniesp.unibolos.internal.encomenda.entity.StatusEncomenda;
import uniesp.unibolos.internal.encomenda.mapper.EncomendaMapper;
import uniesp.unibolos.internal.encomenda.repository.EncomendaRepository;
import uniesp.unibolos.internal.funcionario.entity.FuncionarioEntity;
import uniesp.unibolos.internal.funcionario.repository.FuncionarioRepository;
import uniesp.unibolos.internal.historico.entity.TipoOperacaoHistorico;
import uniesp.unibolos.internal.historico.service.HistoricoService;
import uniesp.unibolos.internal.pagamento.repository.PagamentoRepository;
import uniesp.unibolos.shared.exception.RegraNegocioException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EncomendaServiceTests {

    @Mock private EncomendaRepository encomendaRepository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private PagamentoRepository pagamentoRepository;
    @Mock private EncomendaMapper encomendaMapper;
    @Mock private HistoricoService historicoService;
    @Spy private EncomendaValidacaoService validacaoService = new EncomendaValidacaoService();
    @InjectMocks private EncomendaService encomendaService;

    @Test
    void deveCriarEncomendaERegistrarHistoricoDeCriacao() {
        ClienteEntity cliente = cliente(true);
        FuncionarioEntity funcionario = funcionario();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(funcionarioRepository.findById(2L)).thenReturn(Optional.of(funcionario));
        when(encomendaMapper.converterParaResponse(any(EncomendaEntity.class))).thenReturn(null);

        encomendaService.criarEncomenda(novaEncomenda());

        verify(encomendaRepository).save(any(EncomendaEntity.class));
        verify(historicoService).registrar(any(EncomendaEntity.class), eq(funcionario),
                eq(TipoOperacaoHistorico.CRIACAO), eq(null), eq("SOLICITADA"), eq("Encomenda criada"));
    }

    @Test
    void naoDeveCriarEncomendaParaClienteInativo() {
        ClienteEntity cliente = cliente(false);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        assertThatThrownBy(() -> encomendaService.criarEncomenda(novaEncomenda()))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Cliente inativo não pode ser associado a uma nova encomenda.");

        verify(encomendaRepository, never()).save(any());
        verify(historicoService, never()).registrar(any(), any(), any(), any(), any(), any());
    }

    @Test
    void deveAtualizarStatusERegistrarHistorico() {
        EncomendaEntity encomenda = encomenda(StatusEncomenda.SOLICITADA);
        FuncionarioEntity funcionario = funcionario();
        when(encomendaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(encomenda));
        when(funcionarioRepository.findById(2L)).thenReturn(Optional.of(funcionario));
        when(encomendaMapper.converterParaResponse(encomenda)).thenReturn(null);

        encomendaService.atualizarStatus(10L,
                new AtualizarStatusEncomendaRequest(2L, StatusEncomenda.ORCAMENTO_ENVIADO, "Orçamento enviado"));

        assertThat(encomenda.getStatus()).isEqualTo(StatusEncomenda.ORCAMENTO_ENVIADO);
        verify(historicoService).registrar(encomenda, funcionario, TipoOperacaoHistorico.MUDANCA_STATUS,
                "SOLICITADA", "ORCAMENTO_ENVIADO", "Orçamento enviado");
    }

    @Test
    void naoDeveEntregarEncomendaComSaldoPendente() {
        EncomendaEntity encomenda = encomenda(StatusEncomenda.EM_PRODUCAO);
        when(encomendaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(encomenda));
        when(pagamentoRepository.somarPagamentosAtivosPorEncomenda(10L))
                .thenReturn(new BigDecimal("249.99"));

        assertThatThrownBy(() -> encomendaService.atualizarStatus(10L,
                new AtualizarStatusEncomendaRequest(2L, StatusEncomenda.ENTREGUE, "Entrega")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Saldo pendente: 0.01");

        assertThat(encomenda.getStatus()).isEqualTo(StatusEncomenda.EM_PRODUCAO);
        verify(funcionarioRepository, never()).findById(2L);
        verify(historicoService, never()).registrar(any(), any(), any(), any(), any(), any());
    }

    @Test
    void deveEntregarEncomendaQuandoTotalEstiverPago() {
        EncomendaEntity encomenda = encomenda(StatusEncomenda.EM_PRODUCAO);
        FuncionarioEntity funcionario = funcionario();
        when(encomendaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(encomenda));
        when(pagamentoRepository.somarPagamentosAtivosPorEncomenda(10L))
                .thenReturn(new BigDecimal("250.00"));
        when(funcionarioRepository.findById(2L)).thenReturn(Optional.of(funcionario));
        when(encomendaMapper.converterParaResponse(encomenda)).thenReturn(null);

        encomendaService.atualizarStatus(10L,
                new AtualizarStatusEncomendaRequest(2L, StatusEncomenda.ENTREGUE, "Pagamento confirmado"));

        assertThat(encomenda.getStatus()).isEqualTo(StatusEncomenda.ENTREGUE);
        verify(historicoService).registrar(encomenda, funcionario, TipoOperacaoHistorico.MUDANCA_STATUS,
                "EM_PRODUCAO", "ENTREGUE", "Pagamento confirmado");
    }

    @Test
    void naoDeveRegistrarHistoricoQuandoTransicaoForInvalida() {
        EncomendaEntity encomenda = encomenda(StatusEncomenda.SOLICITADA);
        when(encomendaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(encomenda));

        assertThatThrownBy(() -> encomendaService.atualizarStatus(10L,
                new AtualizarStatusEncomendaRequest(2L, StatusEncomenda.ENTREGUE, "Pular etapas")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Transição de status inválida");

        verify(historicoService, never()).registrar(any(), any(), any(), any(), any(), any());
    }

    @Test
    void deveCancelarERegistrarHistoricoDeCancelamento() {
        EncomendaEntity encomenda = encomenda(StatusEncomenda.SOLICITADA);
        FuncionarioEntity funcionario = funcionario();
        when(encomendaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(encomenda));
        when(funcionarioRepository.findById(2L)).thenReturn(Optional.of(funcionario));
        when(encomendaMapper.converterParaResponse(encomenda)).thenReturn(null);

        EncomendaResumoResponse response = encomendaService.cancelarEncomenda(10L,
                new CancelarEncomendaRequest(2L, "Solicitação do cliente"));

        assertThat(encomenda.getStatus()).isEqualTo(StatusEncomenda.CANCELADA);
        assertThat(response).isNull();
        verify(historicoService).registrar(encomenda, funcionario, TipoOperacaoHistorico.CANCELAMENTO,
                "SOLICITADA", "CANCELADA", "Solicitação do cliente");
    }

    @Test
    void deveRespeitarLimiteDeMilCaracteresNoHistoricoDeEdicao() {
        EncomendaEntity encomenda = encomenda(StatusEncomenda.SOLICITADA);
        FuncionarioEntity funcionario = funcionario();
        String motivo = "m".repeat(1000);
        when(encomendaRepository.buscarPorIdComBloqueio(10L)).thenReturn(Optional.of(encomenda));
        when(funcionarioRepository.findById(2L)).thenReturn(Optional.of(funcionario));
        when(pagamentoRepository.somarPagamentosAtivosPorEncomenda(10L)).thenReturn(BigDecimal.ZERO);
        when(encomendaMapper.converterParaResponse(encomenda)).thenReturn(null);

        encomendaService.atualizarEncomenda(10L, new AtualizarEncomendaRequest(
                2L, "Bolo atualizado", 2, new BigDecimal("250.00"), LocalDate.of(2099, 12, 31), null, motivo));

        ArgumentCaptor<String> observacao = ArgumentCaptor.forClass(String.class);
        verify(historicoService).registrar(eq(encomenda), eq(funcionario), eq(TipoOperacaoHistorico.EDICAO),
                eq("SOLICITADA"), eq("SOLICITADA"), observacao.capture());
        assertThat(observacao.getValue()).hasSize(1000).isEqualTo(motivo);
    }

    private CriarEncomendaRequest novaEncomenda() {
        return new CriarEncomendaRequest(1L, 2L, "Bolo", 1, new BigDecimal("250.00"),
                LocalDate.of(2099, 12, 31), "Teste");
    }

    private ClienteEntity cliente(boolean ativo) {
        ClienteEntity cliente = new ClienteEntity("Ana", "123.456.789-09", "85987654321",
                "ana@example.com", "Fortaleza");
        if (!ativo) cliente.desativar();
        return cliente;
    }

    private FuncionarioEntity funcionario() {
        return new FuncionarioEntity("Atendente", "Atendente", "atendente@example.com", "85987654322");
    }

    private EncomendaEntity encomenda(StatusEncomenda status) {
        EncomendaEntity encomenda = new EncomendaEntity("Bolo", 1, new BigDecimal("250.00"),
                LocalDate.of(2099, 12, 31), status, "Teste");
        ReflectionTestUtils.setField(encomenda, "id_encomenda", 10L);
        return encomenda;
    }
}
