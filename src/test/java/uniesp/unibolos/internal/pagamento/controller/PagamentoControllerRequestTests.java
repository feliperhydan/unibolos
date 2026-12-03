package uniesp.unibolos.internal.pagamento.controller;

import uniesp.unibolos.internal.pagamento.dto.PagamentoResponse;
import uniesp.unibolos.internal.pagamento.dto.RegistrarPagamentoRequest;
import uniesp.unibolos.internal.pagamento.entity.FormaPagamento;
import uniesp.unibolos.internal.pagamento.service.PagamentoService;
import uniesp.unibolos.shared.exception.RecursoNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PagamentoController.class)
class PagamentoControllerRequestTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PagamentoService pagamentoService;

    @Test
    void deveRegistrarPagamentoComRequisicaoValida() throws Exception {
        PagamentoResponse response = pagamento(FormaPagamento.PIX);
        when(pagamentoService.registrar(any(RegistrarPagamentoRequest.class))).thenReturn(response);

        mockMvc.perform(post("/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id_encomenda": 3,
                                  "valor": 90.00,
                                  "formaPagamento": "PIX"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id_pagamento").value(12))
                .andExpect(jsonPath("$.id_encomenda").value(3))
                .andExpect(jsonPath("$.valor").value(90.00))
                .andExpect(jsonPath("$.dataPagamento").value("2026-11-30T10:00:00"))
                .andExpect(jsonPath("$.formaPagamento").value("PIX"))
                .andExpect(jsonPath("$.estornado").value(false))
                .andExpect(jsonPath("$.estornadoEm").value(org.hamcrest.Matchers.nullValue()));

        verify(pagamentoService).registrar(any(RegistrarPagamentoRequest.class));
    }

    @Test
    void deveRetornarErrosDeValidacaoPorCampo() throws Exception {
        mockMvc.perform(post("/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id_encomenda": 0,
                                  "valor": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados de requisição inválidos"))
                .andExpect(jsonPath("$.erros.id_encomenda").value("O ID da encomenda deve ser positivo"))
                .andExpect(jsonPath("$.erros.valor").value("O valor do pagamento deve ser maior que zero"))
                .andExpect(jsonPath("$.erros.formaPagamento").value("A forma de pagamento é obrigatória"));
    }

    @Test
    void deveRetornar409QuandoHouverConflitoDeIntegridade() throws Exception {
        when(pagamentoService.registrar(any(RegistrarPagamentoRequest.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate key"));

        mockMvc.perform(post("/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id_encomenda": 3,
                                  "valor": 90.00,
                                  "formaPagamento": "PIX"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito de dados"))
                .andExpect(jsonPath("$.detail").value(
                        "Um registro com os dados informados já existe ou viola uma restrição de integridade."));
    }

    @Test
    void deveRetornar400QuandoFormaPagamentoNaoPertenceAoEnum() throws Exception {
        mockMvc.perform(post("/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id_encomenda": 3,
                                  "valor": 90.00,
                                  "formaPagamento": "CREDITO_LOJA"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados de requisição inválidos"))
                .andExpect(jsonPath("$.detail").value(
                        "Verifique os tipos, formatos e valores informados no corpo da requisição."));
    }

    @Test
    void deveRetornar404ComDadosDoRecursoQuandoPagamentoNaoExiste() throws Exception {
        when(pagamentoService.buscarPorId(99L))
                .thenThrow(new RecursoNaoEncontradoException("Pagamento", 99L));

        mockMvc.perform(get("/pagamentos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.recurso").value("Pagamento"))
                .andExpect(jsonPath("$.identificador").value(99));
    }

    @Test
    void deveConsultarPagamentoPorId() throws Exception {
        when(pagamentoService.buscarPorId(12L)).thenReturn(pagamento(FormaPagamento.PIX));

        mockMvc.perform(get("/pagamentos/12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id_pagamento").value(12))
                .andExpect(jsonPath("$.id_encomenda").value(3))
                .andExpect(jsonPath("$.valor").value(90.00))
                .andExpect(jsonPath("$.dataPagamento").value("2026-11-30T10:00:00"))
                .andExpect(jsonPath("$.formaPagamento").value("PIX"))
                .andExpect(jsonPath("$.estornado").value(false))
                .andExpect(jsonPath("$.estornadoEm").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void deveInformarDataEEstadoDoEstorno() throws Exception {
        LocalDateTime estornadoEm = LocalDateTime.of(2026, 12, 2, 16, 55, 5, 701000000);
        when(pagamentoService.estornar(12L)).thenReturn(new PagamentoResponse(
                12L, 3L, new BigDecimal("90.00"), LocalDateTime.of(2026, 11, 30, 10, 0),
                FormaPagamento.PIX, true, estornadoEm));

        mockMvc.perform(patch("/pagamentos/12/estorno"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estornado").value(true))
                .andExpect(jsonPath("$.estornadoEm").value("2026-12-02T16:55:05.701"));
    }

    @Test
    void deveListarPagamentosDeUmaEncomenda() throws Exception {
        when(pagamentoService.listarPorEncomenda(eq(3L), any()))
                .thenReturn(new PageImpl<>(List.of(pagamento(FormaPagamento.PIX)), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/pagamentos/encomenda/3").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id_pagamento").value(12))
                .andExpect(jsonPath("$.content[0].id_encomenda").value(3))
                .andExpect(jsonPath("$.content[0].valor").value(90.00))
                .andExpect(jsonPath("$.content[0].formaPagamento").value("PIX"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    private PagamentoResponse pagamento(FormaPagamento formaPagamento) {
        return new PagamentoResponse(
                12L,
                3L,
                new BigDecimal("90.00"),
                LocalDateTime.of(2026, 11, 30, 10, 0),
                formaPagamento,
                false,
                null);
    }
}
