package pe.edu.unamba.refindcampus.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.unamba.refindcampus.entity.EntityReclamacion;

@Repository
public interface RepositoryReclamacion extends JpaRepository<EntityReclamacion, Long>, ReclamacionRepositoryCustom {

	boolean existsByObjetoIdAndUsuarioId(Long objetoId, Long usuarioId);

	boolean existsByObjetoId(Long objetoId);
}
