package uniesp.unibolos.internal.pagamento.repository;

import uniesp.unibolos.internal.pagamento.entity.PagamentoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface PagamentoRepository extends JpaRepository<PagamentoEntity, Long> {

    @Query("SELECT p FROM PagamentoEntity p WHERE p.encomenda.id_encomenda = :idEncomenda")
    Page<PagamentoEntity> listarPorEncomenda(@Param("idEncomenda") Long idEncomenda, Pageable pageable);

    @Query("SELECT COALESCE(SUM(p.valor), 0) FROM PagamentoEntity p "
            + "WHERE p.encomenda.id_encomenda = :idEncomenda AND p.estornadoEm IS NULL")
    BigDecimal somarPagamentosAtivosPorEncomenda(@Param("idEncomenda") Long idEncomenda);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PagamentoEntity p WHERE p.idPagamento = :id")
    Optional<PagamentoEntity> buscarPorIdComBloqueio(@Param("id") Long id);
}
