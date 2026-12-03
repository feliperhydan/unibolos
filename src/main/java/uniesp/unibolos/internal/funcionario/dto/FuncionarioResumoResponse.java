package uniesp.unibolos.internal.funcionario.dto;

import java.time.LocalDateTime;

public record FuncionarioResumoResponse(
        Long id_funcionario,
        String nome,
        String cargo,
        String email,
        String telefone,
        boolean ativo,
        LocalDateTime admitidoEm
) {
}
