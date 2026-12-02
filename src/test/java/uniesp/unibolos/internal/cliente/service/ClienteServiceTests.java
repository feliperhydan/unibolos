package uniesp.unibolos.internal.cliente.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import uniesp.unibolos.internal.cliente.dto.AtualizarClienteRequest;
import uniesp.unibolos.internal.cliente.dto.ClienteResumoResponse;
import uniesp.unibolos.internal.cliente.entity.ClienteEntity;
import uniesp.unibolos.internal.cliente.repository.ClienteRepository;
import uniesp.unibolos.shared.exception.RecursoNaoEncontradoException;
import uniesp.unibolos.shared.exception.RegraNegocioException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTests {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    void deveAtualizarNomeEmailETelefoneMantendoCpfEEndereco() {
        ClienteEntity cliente = cliente(1L);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.emailPertenceAOutroCliente("ana.nova@example.com", 1L)).thenReturn(false);
        when(clienteRepository.telefonePertenceAOutroCliente("(85) 99000-1111", 1L)).thenReturn(false);

        ClienteResumoResponse response = clienteService.atualizarCliente(1L,
                new AtualizarClienteRequest("Ana Souza", "ana.nova@example.com", "(85) 99000-1111"));

        assertThat(response.nome()).isEqualTo("Ana Souza");
        assertThat(response.email()).isEqualTo("ana.nova@example.com");
        assertThat(response.telefone()).isEqualTo("(85) 99000-1111");
        assertThat(response.cpf()).isEqualTo("123.456.789-09");
        assertThat(response.endereco()).isEqualTo("Rua das Flores, 120");
        assertThat(cliente.getCpf()).isEqualTo("123.456.789-09");
        assertThat(cliente.getEndereco()).isEqualTo("Rua das Flores, 120");
    }

    @Test
    void devePermitirManterOMesmoEmailETelefoneDoProprioCliente() {
        ClienteEntity cliente = cliente(1L);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.emailPertenceAOutroCliente("ana@example.com", 1L)).thenReturn(false);
        when(clienteRepository.telefonePertenceAOutroCliente("(85) 99911-2233", 1L)).thenReturn(false);

        ClienteResumoResponse response = clienteService.atualizarCliente(1L,
                new AtualizarClienteRequest("Ana Beatriz", "ana@example.com", "(85) 99911-2233"));

        assertThat(response.nome()).isEqualTo("Ana Beatriz");
        assertThat(response.email()).isEqualTo("ana@example.com");
    }

    @Test
    void deveLancarErroQuandoClienteNaoExisteAoAtualizar() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.atualizarCliente(99L,
                new AtualizarClienteRequest("Ana", "ana@example.com", "(85) 99911-2233")))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void deveLancarErroQuandoEmailPertenceAOutroCliente() {
        ClienteEntity cliente = cliente(1L);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.emailPertenceAOutroCliente("outro@example.com", 1L)).thenReturn(true);

        assertThatThrownBy(() -> clienteService.atualizarCliente(1L,
                new AtualizarClienteRequest("Ana", "outro@example.com", "(85) 99911-2233")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Já existe outro cliente cadastrado com este e-mail.");

        assertThat(cliente.getEmail()).isEqualTo("ana@example.com");
    }

    @Test
    void deveLancarErroQuandoTelefonePertenceAOutroCliente() {
        ClienteEntity cliente = cliente(1L);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.emailPertenceAOutroCliente("ana@example.com", 1L)).thenReturn(false);
        when(clienteRepository.telefonePertenceAOutroCliente("(85) 98822-3344", 1L)).thenReturn(true);

        assertThatThrownBy(() -> clienteService.atualizarCliente(1L,
                new AtualizarClienteRequest("Ana", "ana@example.com", "(85) 98822-3344")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Já existe outro cliente cadastrado com este telefone.");

        assertThat(cliente.getTelefone()).isEqualTo("(85) 99911-2233");
    }

    @Test
    void deveInativarCliente() {
        ClienteEntity cliente = cliente(1L);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        ClienteResumoResponse response = clienteService.inativarCliente(1L);

        assertThat(response.ativo()).isFalse();
        assertThat(cliente.isAtivo()).isFalse();
    }

    @Test
    void deveAtivarClienteInativo() {
        ClienteEntity cliente = cliente(1L);
        cliente.desativar();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        ClienteResumoResponse response = clienteService.ativarCliente(1L);

        assertThat(response.ativo()).isTrue();
        assertThat(cliente.isAtivo()).isTrue();
    }

    @Test
    void ativarEInativarDevemSerIdempotentes() {
        ClienteEntity cliente = cliente(1L);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        assertThat(clienteService.ativarCliente(1L).ativo()).isTrue();
        assertThat(clienteService.inativarCliente(1L).ativo()).isFalse();
        assertThat(clienteService.inativarCliente(1L).ativo()).isFalse();
    }

    @Test
    void deveLancarErroQuandoClienteNaoExisteAoAtivarOuInativar() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.ativarCliente(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> clienteService.inativarCliente(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    private ClienteEntity cliente(Long id) {
        ClienteEntity cliente = new ClienteEntity(
                "Ana Beatriz Lima",
                "123.456.789-09",
                "(85) 99911-2233",
                "ana@example.com",
                "Rua das Flores, 120");
        ReflectionTestUtils.setField(cliente, "id_cliente", id);
        return cliente;
    }
}
