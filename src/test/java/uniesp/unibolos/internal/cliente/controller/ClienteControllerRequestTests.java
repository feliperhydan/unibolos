package uniesp.unibolos.internal.cliente.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uniesp.unibolos.internal.cliente.dto.AtualizarClienteRequest;
import uniesp.unibolos.internal.cliente.dto.ClienteResumoResponse;
import uniesp.unibolos.internal.cliente.service.ClienteService;
import uniesp.unibolos.shared.exception.RecursoNaoEncontradoException;
import uniesp.unibolos.shared.exception.RegraNegocioException;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClienteController.class)
class ClienteControllerRequestTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClienteService clienteService;

    @Test
    void deveAtualizarClienteComRequisicaoValida() throws Exception {
        when(clienteService.atualizarCliente(eq(1L), any(AtualizarClienteRequest.class)))
                .thenReturn(cliente(true));

        mockMvc.perform(put("/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Ana Beatriz Lima",
                                  "email": "ana.nova@example.com",
                                  "telefone": "(85) 99911-2233"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Ana Beatriz Lima"))
                .andExpect(jsonPath("$.email").value("ana.nova@example.com"))
                .andExpect(jsonPath("$.telefone").value("(85) 99911-2233"));

        verify(clienteService).atualizarCliente(eq(1L), any(AtualizarClienteRequest.class));
    }

    @Test
    void deveRetornarErrosDeValidacaoPorCampoAoAtualizar() throws Exception {
        mockMvc.perform(put("/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "",
                                  "email": "email-invalido",
                                  "telefone": "123"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados de requisição inválidos"))
                .andExpect(jsonPath("$.erros.nome").value("O nome é obrigatório"))
                .andExpect(jsonPath("$.erros.email").value("E-mail inválido"))
                .andExpect(jsonPath("$.erros.telefone").value("Telefone inválido"));

        verifyNoInteractions(clienteService);
    }

    @Test
    void deveRetornar404QuandoAtualizarClienteInexistente() throws Exception {
        when(clienteService.atualizarCliente(eq(99L), any(AtualizarClienteRequest.class)))
                .thenThrow(new RecursoNaoEncontradoException("Cliente", 99L));

        mockMvc.perform(put("/clientes/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Ana Beatriz Lima",
                                  "email": "ana.nova@example.com",
                                  "telefone": "(85) 99911-2233"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.recurso").value("Cliente"))
                .andExpect(jsonPath("$.identificador").value(99));
    }

    @Test
    void deveRetornar422QuandoEmailJaPertenceAOutroCliente() throws Exception {
        when(clienteService.atualizarCliente(eq(1L), any(AtualizarClienteRequest.class)))
                .thenThrow(new RegraNegocioException("Já existe outro cliente cadastrado com este e-mail."));

        mockMvc.perform(put("/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Ana Beatriz Lima",
                                  "email": "carlos.souza@example.com",
                                  "telefone": "(85) 99911-2233"
                                }
                                """))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Regra de negócio violada"))
                .andExpect(jsonPath("$.detail").value("Já existe outro cliente cadastrado com este e-mail."));
    }

    @Test
    void naoDevePassarCpfNemEnderecoAoServicoDeAtualizacao() throws Exception {
        when(clienteService.atualizarCliente(eq(1L), any(AtualizarClienteRequest.class)))
                .thenReturn(cliente(true));

        mockMvc.perform(put("/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Ana Beatriz Lima",
                                  "email": "ana.nova@example.com",
                                  "telefone": "(85) 99911-2233",
                                  "cpf": "000.000.000-00",
                                  "endereco": "Outro endereço"
                                }
                                """))
                .andExpect(status().isOk());

        // O contrato de edição só carrega nome, e-mail e telefone.
        org.assertj.core.api.Assertions.assertThat(AtualizarClienteRequest.class.getRecordComponents())
                .extracting(component -> component.getName())
                .containsExactly("nome", "email", "telefone");
    }

    @Test
    void deveInativarCliente() throws Exception {
        when(clienteService.inativarCliente(1L)).thenReturn(cliente(false));

        mockMvc.perform(patch("/clientes/1/inativar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.ativo").value(false));
    }

    @Test
    void deveAtivarCliente() throws Exception {
        when(clienteService.ativarCliente(1L)).thenReturn(cliente(true));

        mockMvc.perform(patch("/clientes/1/ativar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void deveRetornar404QuandoAtivarOuInativarClienteInexistente() throws Exception {
        when(clienteService.ativarCliente(99L))
                .thenThrow(new RecursoNaoEncontradoException("Cliente", 99L));
        when(clienteService.inativarCliente(99L))
                .thenThrow(new RecursoNaoEncontradoException("Cliente", 99L));

        mockMvc.perform(patch("/clientes/99/ativar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.recurso").value("Cliente"));

        mockMvc.perform(patch("/clientes/99/inativar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.recurso").value("Cliente"));
    }

    private ClienteResumoResponse cliente(boolean ativo) {
        return new ClienteResumoResponse(
                1L,
                "Ana Beatriz Lima",
                "123.456.789-09",
                "(85) 99911-2233",
                "ana.nova@example.com",
                "Rua das Flores, 120, Aldeota, Fortaleza - CE",
                LocalDateTime.of(2026, 10, 2, 9, 30),
                ativo);
    }
}

