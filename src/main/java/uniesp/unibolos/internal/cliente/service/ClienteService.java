package uniesp.unibolos.internal.cliente.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uniesp.unibolos.internal.cliente.dto.AtualizarClienteRequest;
import uniesp.unibolos.internal.cliente.dto.ClienteResumoResponse;
import uniesp.unibolos.internal.cliente.dto.CriarClienteRequest;
import uniesp.unibolos.internal.cliente.dto.CriarClienteResponse;
import uniesp.unibolos.internal.cliente.entity.ClienteEntity;
import uniesp.unibolos.internal.cliente.mapper.ClienteMapper;
import uniesp.unibolos.internal.cliente.repository.ClienteRepository;
import uniesp.unibolos.shared.exception.RecursoNaoEncontradoException;
import uniesp.unibolos.shared.exception.RegraNegocioException;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    @Transactional
    public CriarClienteResponse criarCliente(CriarClienteRequest request) {
        ClienteEntity cliente = ClienteMapper.converteParaEntidade(request);
        clienteRepository.save(cliente);
        return ClienteMapper.converterParaResposta(cliente);
    }

    @Transactional
    public ClienteResumoResponse atualizarCliente(Long id, AtualizarClienteRequest request) {
        ClienteEntity cliente = buscarEntidadePorId(id);

        validarEmailDisponivel(request.email(), id);
        validarTelefoneDisponivel(request.telefone(), id);

        cliente.alterarNome(request.nome());
        cliente.alterarEmail(request.email());
        cliente.alterarTelefone(request.telefone());

        return ClienteMapper.paraResumoResposta(cliente);
    }

    @Transactional
    public ClienteResumoResponse inativarCliente(Long id) {
        ClienteEntity cliente = buscarEntidadePorId(id);
        cliente.desativar();
        return ClienteMapper.paraResumoResposta(cliente);
    }

    @Transactional
    public ClienteResumoResponse ativarCliente(Long id) {
        ClienteEntity cliente = buscarEntidadePorId(id);
        cliente.ativar();
        return ClienteMapper.paraResumoResposta(cliente);
    }

    @Transactional(readOnly = true)
    public Page<ClienteResumoResponse> listarClientes(Pageable pageable) {
        return clienteRepository.findAllByAtivoTrue(pageable).map(ClienteMapper::paraResumoResposta);
    }

    @Transactional(readOnly = true)
    public ClienteResumoResponse buscarPorId(Long id) {
        ClienteEntity cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
        return ClienteMapper.paraResumoResposta(cliente);
    }

    private ClienteEntity buscarEntidadePorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }

    private void validarEmailDisponivel(String email, Long idCliente) {
        if (clienteRepository.emailPertenceAOutroCliente(email, idCliente)) {
            throw new RegraNegocioException("Já existe outro cliente cadastrado com este e-mail.");
        }
    }

    private void validarTelefoneDisponivel(String telefone, Long idCliente) {
        if (clienteRepository.telefonePertenceAOutroCliente(telefone, idCliente)) {
            throw new RegraNegocioException("Já existe outro cliente cadastrado com este telefone.");
        }
    }
}
