package uniesp.unibolos.internal.historico.mapper;

import org.springframework.stereotype.Component;
import uniesp.unibolos.internal.historico.dto.HistoricoResponse;
import uniesp.unibolos.internal.historico.entity.HistoricoEntity;

@Component
public class HistoricoMapper {
    public HistoricoResponse converterParaResponse(HistoricoEntity historico) {
        return new HistoricoResponse(
                historico.getId_historico(),
                historico.getEncomenda().getId_encomenda(),
                historico.getTipoOperacao(),
                historico.getStatusAnterior(),
                historico.getStatusNovo(),
                historico.getDataRegistro(),
                historico.getObservacao(),
                historico.getFuncionario().getIdFuncionario()
        );
    }
}
