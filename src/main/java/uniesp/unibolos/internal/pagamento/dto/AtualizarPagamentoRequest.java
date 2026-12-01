package uniesp.unibolos.internal.pagamento.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import uniesp.unibolos.internal.pagamento.entity.FormaPagamento;

import java.math.BigDecimal;

public record AtualizarPagamentoRequest(

        @NotNull(message = "O valor do pagamento é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor do pagamento deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "O valor deve ter no máximo 8 dígitos inteiros e 2 casas decimais")
        BigDecimal valor,

        @NotNull(message = "A forma de pagamento é obrigatória")
        FormaPagamento formaPagamento

) {
}
