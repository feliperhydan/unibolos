package uniesp.unibolos.internal.encomenda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record AtualizarEncomendaRequest(
        @NotNull @Positive Long id_funcionario,
        @NotBlank @Size(max = 5000) String descricao,
        @Positive int quantidade,
        @NotNull @Positive BigDecimal valorTotal,
        @NotNull LocalDate dataEntrega,
        @Size(max = 5000) String observacoes,
        @Size(max = 1000) String motivo
) {}
