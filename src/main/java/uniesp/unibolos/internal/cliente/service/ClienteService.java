package uniesp.unibolos.internal.cliente.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import uniesp.unibolos.internal.cliente.dto.ClienteResumoResponse;
import uniesp.unibolos.internal.cliente.dto.CriarClienteRequest;
import uniesp.unibolos.internal.cliente.dto.CriarClienteResponse;
import uniesp.unibolos.internal.cliente.entity.ClienteEntity;
import uniesp.unibolos.internal.cliente.mapper.ClienteMapper;
import uniesp.unibolos.internal.cliente.repository.ClienteRepository;
import uniesp.unibolos.shared.exception.RecursoNaoEncontradoException;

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
    public void inativarCliente(Long id) {
        ClienteEntity cliente = clienteRepository.findById(id).orElseThrow(() ->
                new RecursoNaoEncontradoException("Cliente", id));
        cliente.desativar();
    }

    @Transactional
    public void ativarCliente(Long id) {
        ClienteEntity cliente = clienteRepository.findById(id).orElseThrow(() ->
                new RecursoNaoEncontradoException("Cliente", id));
        cliente.ativar();
    }

    @Transactional
    public Page<ClienteResumoResponse> listarClientes(Pageable pageable) {
        return clienteRepository.findAllByAtivoTrue(pageable).map(ClienteMapper::paraResumoResposta);
    }

    @Transactional
    public ClienteResumoResponse buscarPorId(Long id) {
        ClienteEntity cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException(id));
        return ClienteMapper.paraResumoResposta(cliente);
    }
}
