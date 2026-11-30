
package uniesp.unibolos.internal.encomenda.service;

import uniesp.unibolos.internal.encomenda.entity.EncomendaEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
public class EncomendaValidacaoService {

    private static final Set<String> STATUS_VALIDOS = Set.of(
            "SOLICITADA",
            "ORCAMENTO_ENVIADO",
            "CONFIRMADA",
            "EM_PRODUCAO",
            "ENTREGUE",
            "CANCELADA"
    );

    public String validarStatus(String status) {

        if (status == null || status.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Status de encomenda inválido"
            );
        }

        String statusNormalizado = status.trim().toUpperCase();

        if (!STATUS_VALIDOS.contains(statusNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Status de encomenda inválido"
            );
        }

        return statusNormalizado;
    }

    public void validarEncomendaNaoFinalizada(EncomendaEntity encomenda) {

        if ("ENTREGUE".equals(encomenda.getStatus())
                || "CANCELADA".equals(encomenda.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Não é possível alterar uma encomenda entregue ou cancelada"
            );
        }
    }
}
