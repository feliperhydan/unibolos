package uniesp.unibolos.internal.pagamento.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(
        Long id_pagamento,
        Long id_encomenda,
        BigDecimal valor,
        LocalDateTime dataPagamento,
        String formaPagamento
) {
}
