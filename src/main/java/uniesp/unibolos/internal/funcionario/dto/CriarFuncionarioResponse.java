
package uniesp.unibolos.internal.funcionario.dto;

public record CriarFuncionarioResponse(
        Long id_funcionario,
        String nome,
        String cargo,
        Boolean ativo
) {
}

