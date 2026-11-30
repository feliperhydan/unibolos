package uniesp.unibolos.internal.funcionario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CriarFuncionarioRequest(
        @NotBlank
        String nome,

        @NotBlank
        String cargo,

        @Email
        @NotBlank
        String email,

        @NotBlank
        String telefone
) {
}
