package uniesp.unibolos.internal.encomenda.mapper;

import uniesp.unibolos.internal.encomenda.dto.EncomendaResumoResponse;
import uniesp.unibolos.internal.encomenda.entity.EncomendaEntity;
import org.springframework.stereotype.Component;

@Component
public class EncomendaMapper {

    public EncomendaResumoResponse converterParaResponse(EncomendaEntity encomenda) {

        return new EncomendaResumoResponse(
                encomenda.getId_encomenda(),
                encomenda.getCliente().getId_cliente(),
                encomenda.getFuncionario().getIdFuncionario(),
                encomenda.getDescricao(),
                encomenda.getQuantidade(),
                encomenda.getValorTotal(),
                encomenda.getDataPedido(),
                encomenda.getDataEntrega(),
                encomenda.getStatus(),
                encomenda.getObservacoes()
        );
    }
}
