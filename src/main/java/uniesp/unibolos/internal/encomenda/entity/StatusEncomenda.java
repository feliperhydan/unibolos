package uniesp.unibolos.internal.encomenda.entity;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum StatusEncomenda {
    SOLICITADA,
    ORCAMENTO_ENVIADO,
    CONFIRMADA,
    EM_PRODUCAO,
    ENTREGUE,
    CANCELADA;

    private static final Map<StatusEncomenda, Set<StatusEncomenda>> TRANSICOES =
            new EnumMap<>(StatusEncomenda.class);

    static {
        TRANSICOES.put(SOLICITADA, EnumSet.of(ORCAMENTO_ENVIADO, CANCELADA));
        TRANSICOES.put(ORCAMENTO_ENVIADO, EnumSet.of(CONFIRMADA, CANCELADA));
        TRANSICOES.put(CONFIRMADA, EnumSet.of(EM_PRODUCAO, CANCELADA));
        TRANSICOES.put(EM_PRODUCAO, EnumSet.of(ENTREGUE, CANCELADA));
        TRANSICOES.put(ENTREGUE, EnumSet.noneOf(StatusEncomenda.class));
        TRANSICOES.put(CANCELADA, EnumSet.noneOf(StatusEncomenda.class));
    }

    public Set<StatusEncomenda> proximosPermitidos() {
        return Set.copyOf(TRANSICOES.get(this));
    }

    public boolean podeIrPara(StatusEncomenda destino) {
        return destino != null && TRANSICOES.get(this).contains(destino);
    }

    public boolean isFinal() {
        return TRANSICOES.get(this).isEmpty();
    }
}
