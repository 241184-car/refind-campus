package pe.edu.unamba.refindcampus.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.unamba.refindcampus.entity.EntityUsuario;

import java.util.Optional;

@Repository
public interface RepositoryUsuario extends JpaRepository<EntityUsuario, Long>, UsuarioRepositoryCustom {

	boolean existsByKeycloakId(String keycloakId);

	boolean existsByEmail(String email);

	Optional<EntityUsuario> findByKeycloakId(String keycloakId);
}
