package uniesp.unibolos.internal.cliente.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uniesp.unibolos.internal.cliente.entity.ClienteEntity;

@Repository
public interface ClienteRepository extends JpaRepository<ClienteEntity, Long> {

    Page<ClienteEntity> findAllByAtivoTrue(Pageable pageable);

    @Query("select count(c) > 0 from ClienteEntity c where c.email = :email and c.id_cliente <> :id")
    boolean emailPertenceAOutroCliente(@Param("email") String email, @Param("id") Long id);

    @Query("select count(c) > 0 from ClienteEntity c where c.telefone = :telefone and c.id_cliente <> :id")
    boolean telefonePertenceAOutroCliente(@Param("telefone") String telefone, @Param("id") Long id);
}
