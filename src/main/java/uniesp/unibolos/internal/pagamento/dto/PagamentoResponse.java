package uniesp.unibolos.internal.pagamento.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import uniesp.unibolos.internal.pagamento.entity.FormaPagamento;

public record PagamentoResponse(
        Long id_pagamento,
        Long id_encomenda,
        BigDecimal valor,
        LocalDateTime dataPagamento,
        FormaPagamento formaPagamento
) {
}
