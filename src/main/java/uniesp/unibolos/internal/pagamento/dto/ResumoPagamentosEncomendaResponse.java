package uniesp.unibolos.internal.pagamento.dto;

import java.math.BigDecimal;

public record ResumoPagamentosEncomendaResponse(
        Long id_encomenda,
        BigDecimal valorTotal,
        BigDecimal totalPago,
        BigDecimal saldoPendente,
        Situacao statusPagamento
) {
    public enum Situacao {
        PENDENTE,
        PARCIAL,
        PAGO
    }
}
