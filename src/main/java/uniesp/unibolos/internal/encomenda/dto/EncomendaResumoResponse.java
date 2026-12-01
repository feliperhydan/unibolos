package uniesp.unibolos.internal.encomenda.dto;

import uniesp.unibolos.internal.encomenda.entity.StatusEncomenda;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record EncomendaResumoResponse(
        Long id_encomenda,
        Long id_cliente,
        Long id_funcionario,
        String descricao,
        int quantidade,
        BigDecimal valorTotal,
        LocalDateTime dataPedido,
        LocalDate dataEntrega,
        StatusEncomenda status,
        String observacoes
) {}
