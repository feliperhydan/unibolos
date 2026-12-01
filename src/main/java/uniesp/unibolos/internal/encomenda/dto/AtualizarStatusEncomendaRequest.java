package uniesp.unibolos.internal.encomenda.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import uniesp.unibolos.internal.encomenda.entity.StatusEncomenda;

public record AtualizarStatusEncomendaRequest(
        @NotNull @Positive Long id_funcionario,
        @NotNull StatusEncomenda status,
        @Size(max = 1000) String motivo
) {}
