package uniesp.unibolos.internal.encomenda.dto;

import org.springframework.format.annotation.DateTimeFormat;
import uniesp.unibolos.internal.encomenda.entity.StatusEncomenda;
import java.time.LocalDate;

public record EncomendaFiltro(
        StatusEncomenda status,
        Long idCliente,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
        TipoData tipoData
) {
    public EncomendaFiltro {
        if (tipoData == null) tipoData = TipoData.ENTREGA;
    }
    public enum TipoData { PEDIDO, ENTREGA }
}
