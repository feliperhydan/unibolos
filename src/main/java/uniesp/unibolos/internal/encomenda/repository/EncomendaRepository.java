package uniesp.unibolos.internal.encomenda.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uniesp.unibolos.internal.encomenda.entity.EncomendaEntity;
import uniesp.unibolos.internal.encomenda.entity.StatusEncomenda;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EncomendaRepository extends JpaRepository<EncomendaEntity, Long>,
        JpaSpecificationExecutor<EncomendaEntity> {

    Page<EncomendaEntity> findByDataEntregaBeforeAndStatusNotIn(
            LocalDate dataEntrega, List<StatusEncomenda> status, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM EncomendaEntity e WHERE e.id_encomenda = :id")
    Optional<EncomendaEntity> buscarPorIdComBloqueio(@Param("id") Long id);
}
