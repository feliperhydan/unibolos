
package uniesp.unibolos.internal.encomenda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AtualizarStatusEncomendaRequest(

        @NotBlank
        @Size(max = 30)
        String status

) {
}
