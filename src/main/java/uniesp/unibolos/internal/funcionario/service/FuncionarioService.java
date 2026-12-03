package uniesp.unibolos.internal.funcionario.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uniesp.unibolos.internal.funcionario.dto.AtualizarFuncionarioRequest;
import uniesp.unibolos.internal.funcionario.dto.CriarFuncionarioRequest;
import uniesp.unibolos.internal.funcionario.dto.CriarFuncionarioResponse;
import uniesp.unibolos.internal.funcionario.dto.FuncionarioResumoResponse;
import uniesp.unibolos.internal.funcionario.entity.FuncionarioEntity;
import uniesp.unibolos.internal.funcionario.mapper.FuncionarioMapper;
import uniesp.unibolos.internal.funcionario.repository.FuncionarioRepository;
import uniesp.unibolos.shared.exception.RecursoNaoEncontradoException;
import uniesp.unibolos.shared.exception.RegraNegocioException;

@Service
@RequiredArgsConstructor
public class FuncionarioService {

    private final FuncionarioRepository funcionarioRepository;

    @Transactional
    public CriarFuncionarioResponse criarFuncionario(CriarFuncionarioRequest request) {
        FuncionarioEntity funcionario = FuncionarioMapper.converteParaEntidade(request);

        funcionarioRepository.save(funcionario);

        return FuncionarioMapper.converterParaResposta(funcionario);
    }

    @Transactional(readOnly = true)
    public Page<FuncionarioResumoResponse> listarFuncionarios(Pageable pageable) {
        return funcionarioRepository.findAllByAtivoTrue(pageable)
                .map(FuncionarioMapper::paraResumoResposta);
    }

    @Transactional(readOnly = true)
    public FuncionarioResumoResponse buscarPorId(Long id) {
        return FuncionarioMapper.paraResumoResposta(buscarEntidadePorId(id));
    }

    @Transactional
    public FuncionarioResumoResponse atualizarFuncionario(Long id, AtualizarFuncionarioRequest request) {
        FuncionarioEntity funcionario = buscarEntidadePorId(id);

        if (funcionarioRepository.emailPertenceAOutroFuncionario(request.email(), id)) {
            throw new RegraNegocioException("Já existe outro funcionário cadastrado com este e-mail.");
        }
        if (funcionarioRepository.telefonePertenceAOutroFuncionario(request.telefone(), id)) {
            throw new RegraNegocioException("Já existe outro funcionário cadastrado com este telefone.");
        }

        funcionario.alterarNome(request.nome());
        funcionario.alterarCargo(request.cargo());
        funcionario.alterarEmail(request.email());
        funcionario.alterarTelefone(request.telefone());

        return FuncionarioMapper.paraResumoResposta(funcionario);
    }

    @Transactional
    public FuncionarioResumoResponse ativarFuncionario(Long id) {
        FuncionarioEntity funcionario = buscarEntidadePorId(id);
        funcionario.ativar();
        return FuncionarioMapper.paraResumoResposta(funcionario);
    }

    @Transactional
    public FuncionarioResumoResponse inativarFuncionario(Long id) {
        FuncionarioEntity funcionario = buscarEntidadePorId(id);
        funcionario.desativar();
        return FuncionarioMapper.paraResumoResposta(funcionario);
    }

    private FuncionarioEntity buscarEntidadePorId(Long id) {
        return funcionarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário", id));
    }
}
