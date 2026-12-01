package uniesp.unibolos.internal.pagamento.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import uniesp.unibolos.internal.pagamento.entity.FormaPagamento;

public record PagamentoResponse(
        Long id_pagamento,
        Long id_encomenda,
        BigDecimal valor,
        LocalDateTime dataPagamento,
        FormaPagamento formaPagamento,
        LocalDateTime estornadoEm
) {
    public PagamentoResponse(Long id_pagamento, Long id_encomenda, BigDecimal valor,
                             LocalDateTime dataPagamento, FormaPagamento formaPagamento) {
        this(id_pagamento, id_encomenda, valor, dataPagamento, formaPagamento, null);
    }
}
