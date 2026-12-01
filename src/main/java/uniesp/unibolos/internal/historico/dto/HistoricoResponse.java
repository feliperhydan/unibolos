package uniesp.unibolos.internal.historico.dto;

import uniesp.unibolos.internal.historico.entity.TipoOperacaoHistorico;
import java.time.LocalDateTime;

public record HistoricoResponse(
        Long id_historico,
        Long id_encomenda,
        TipoOperacaoHistorico tipoOperacao,
        String statusAnterior,
        String statusNovo,
        LocalDateTime dataRegistro,
        String observacao,
        Long id_funcionario
) {}
