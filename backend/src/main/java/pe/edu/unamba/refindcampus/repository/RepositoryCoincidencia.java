package pe.edu.unamba.refindcampus.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.unamba.refindcampus.entity.EntityCoincidencia;

@Repository
public interface RepositoryCoincidencia extends JpaRepository<EntityCoincidencia, Long>, CoincidenciaRepositoryCustom {

	boolean existsByObjetoPerdidoIdAndObjetoEncontradoId(Long objetoPerdidoId, Long objetoEncontradoId);

	boolean existsByObjetoPerdidoIdOrObjetoEncontradoId(Long objetoPerdidoId, Long objetoEncontradoId);
}
