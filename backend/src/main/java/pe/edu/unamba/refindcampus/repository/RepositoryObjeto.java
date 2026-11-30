package pe.edu.unamba.refindcampus.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.unamba.refindcampus.entity.EntityObjeto;

@Repository
public interface RepositoryObjeto extends JpaRepository<EntityObjeto, Long>, ObjetoRepositoryCustom {

	long countByCategoriaId(Long categoriaId);
}
