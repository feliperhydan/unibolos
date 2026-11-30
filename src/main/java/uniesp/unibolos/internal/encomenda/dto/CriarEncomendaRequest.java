
package uniesp.unibolos.internal.encomenda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CriarEncomendaRequest(

        @NotNull
        @Positive
        Long id_cliente,

        @NotNull
        @Positive
        Long id_funcionario,

        @NotBlank
        String descricao,

        @Positive
        int quantidade,

        @NotNull
        @Positive
        BigDecimal valorTotal,

        @NotNull
        LocalDate dataEntrega,

        @NotBlank
        @Size(max = 30)
        String status,

        String observacoes

) {
}
