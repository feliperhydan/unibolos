package uniesp.unibolos.internal.encomenda.service;

import org.springframework.stereotype.Service;
import uniesp.unibolos.internal.encomenda.entity.EncomendaEntity;
import uniesp.unibolos.internal.encomenda.entity.StatusEncomenda;
import uniesp.unibolos.shared.exception.RegraNegocioException;

@Service
public class EncomendaValidacaoService {

    public void validarEncomendaNaoFinalizada(EncomendaEntity encomenda) {
        if (encomenda.getStatus().isFinal()) {
            throw new RegraNegocioException(
                    "Não é possível alterar uma encomenda entregue ou cancelada.");
        }
    }

    public void validarTransicao(StatusEncomenda atual, StatusEncomenda novo) {
        if (!atual.podeIrPara(novo)) {
            throw new RegraNegocioException(
                    "Transição de status inválida: " + atual + " -> " + novo
                            + ". Próximos status permitidos: " + atual.proximosPermitidos());
        }
    }
}
