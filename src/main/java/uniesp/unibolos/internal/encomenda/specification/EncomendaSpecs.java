package uniesp.unibolos.internal.encomenda.specification;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import uniesp.unibolos.internal.encomenda.dto.EncomendaFiltro;
import uniesp.unibolos.internal.encomenda.dto.EncomendaFiltro.TipoData;
import uniesp.unibolos.internal.encomenda.entity.EncomendaEntity;
import uniesp.unibolos.internal.encomenda.entity.StatusEncomenda;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class EncomendaSpecs {
    private EncomendaSpecs() {}

    public static Specification<EncomendaEntity> comFiltro(EncomendaFiltro filtro) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filtro.status() != null) {
                predicates.add(cb.equal(root.get("status"), filtro.status()));
            }
            if (filtro.idCliente() != null) {
                predicates.add(cb.equal(root.get("cliente").get("id_cliente"), filtro.idCliente()));
            }
            if (filtro.tipoData() == TipoData.PEDIDO) {
                if (filtro.dataInicio() != null) {
                    predicates.add(cb.greaterThanOrEqualTo(
                            root.<LocalDateTime>get("dataPedido"), filtro.dataInicio().atStartOfDay()));
                }
                if (filtro.dataFim() != null) {
                    predicates.add(cb.lessThan(
                            root.<LocalDateTime>get("dataPedido"),
                            filtro.dataFim().plusDays(1).atStartOfDay()));
                }
            } else {
                if (filtro.dataInicio() != null) {
                    predicates.add(cb.greaterThanOrEqualTo(
                            root.<LocalDate>get("dataEntrega"), filtro.dataInicio()));
                }
                if (filtro.dataFim() != null) {
                    predicates.add(cb.lessThanOrEqualTo(
                            root.<LocalDate>get("dataEntrega"), filtro.dataFim()));
                }
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
