package uniesp.unibolos.internal.pagamento.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonProperty;
import uniesp.unibolos.internal.pagamento.entity.FormaPagamento;

public record PagamentoResponse(
        @JsonProperty("id_pagamento") Long idPagamento,
        BigDecimal valor,
        LocalDateTime dataPagamento,
        FormaPagamento formaPagamento,
        boolean estornado,
        LocalDateTime estornadoEm
) {
}
