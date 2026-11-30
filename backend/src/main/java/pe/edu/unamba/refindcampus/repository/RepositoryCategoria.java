package pe.edu.unamba.refindcampus.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.unamba.refindcampus.entity.EntityCategoria;

import java.util.Optional;

@Repository
public interface RepositoryCategoria extends JpaRepository<EntityCategoria, Long> {

	boolean existsByNombre(String nombre);

	Optional<EntityCategoria> findByNombre(String nombre);
}
