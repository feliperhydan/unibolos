package uniesp.unibolos.internal.historico.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uniesp.unibolos.internal.historico.entity.HistoricoEntity;

public interface HistoricoRepository extends JpaRepository<HistoricoEntity, Long> {
    @Query("""
            SELECT h FROM HistoricoEntity h
            WHERE h.encomenda.id_encomenda = :idEncomenda
            ORDER BY h.dataRegistro DESC, h.id_historico DESC
            """)
    Page<HistoricoEntity> buscarPorEncomenda(@Param("idEncomenda") Long idEncomenda,
                                             Pageable pageable);
}
