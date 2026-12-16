package pe.edu.unamba.refindcampus.repository;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.unamba.refindcampus.entity.EntityObjeto;

@Repository
public interface RepositoryObjeto extends JpaRepository<EntityObjeto, Long>, ObjetoRepositoryCustom {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select objeto from EntityObjeto objeto where objeto.id = :id")
	Optional<EntityObjeto> findByIdForUpdate(@Param("id") Long id);

	long countByCategoriaId(Long categoriaId);
}
