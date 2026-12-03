package uniesp.unibolos.internal.funcionario.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uniesp.unibolos.internal.funcionario.entity.FuncionarioEntity;

public interface FuncionarioRepository extends JpaRepository<FuncionarioEntity, Long> {

    Page<FuncionarioEntity> findAllByAtivoTrue(Pageable pageable);

    @Query("select count(f) > 0 from FuncionarioEntity f where f.email = :email and f.idFuncionario <> :id")
    boolean emailPertenceAOutroFuncionario(@Param("email") String email, @Param("id") Long id);

    @Query("select count(f) > 0 from FuncionarioEntity f where f.telefone = :telefone and f.idFuncionario <> :id")
    boolean telefonePertenceAOutroFuncionario(@Param("telefone") String telefone, @Param("id") Long id);
}
