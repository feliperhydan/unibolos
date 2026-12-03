
package uniesp.unibolos.internal.funcionario.mapper;

import uniesp.unibolos.internal.funcionario.dto.CriarFuncionarioRequest;
import uniesp.unibolos.internal.funcionario.dto.CriarFuncionarioResponse;
import uniesp.unibolos.internal.funcionario.dto.FuncionarioResumoResponse;
import uniesp.unibolos.internal.funcionario.entity.FuncionarioEntity;

public final class FuncionarioMapper {

    private FuncionarioMapper() {
    }

    public static FuncionarioEntity converteParaEntidade(
            CriarFuncionarioRequest request) {
        return new FuncionarioEntity(
                request.nome(),
                request.cargo(),
                request.email(),
                request.telefone()
        );
    }

    public static CriarFuncionarioResponse converterParaResposta(
            FuncionarioEntity funcionario) {
        return new CriarFuncionarioResponse(
                funcionario.getIdFuncionario(),
                funcionario.getNome(),
                funcionario.getCargo(),
                funcionario.isAtivo()
        );
    }

    public static FuncionarioResumoResponse paraResumoResposta(FuncionarioEntity funcionario) {
        return new FuncionarioResumoResponse(
                funcionario.getIdFuncionario(),
                funcionario.getNome(),
                funcionario.getCargo(),
                funcionario.getEmail(),
                funcionario.getTelefone(),
                funcionario.isAtivo(),
                funcionario.getAdmitidoEm()
        );
    }
}
