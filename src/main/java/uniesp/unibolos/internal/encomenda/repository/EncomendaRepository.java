
package uniesp.unibolos.internal.encomenda.repository;

import uniesp.unibolos.internal.encomenda.entity.EncomendaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface EncomendaRepository extends JpaRepository<EncomendaEntity, Long> {

    Page<EncomendaEntity> findByDataEntregaBeforeAndStatusNotIn(
            LocalDate dataEntrega,
            List<String> status,
            Pageable pageable
    );

}
