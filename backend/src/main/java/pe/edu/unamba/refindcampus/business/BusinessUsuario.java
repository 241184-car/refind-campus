package pe.edu.unamba.refindcampus.business;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.dto.request.RequestUsuarioCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestUsuarioEstadoPatch;
import pe.edu.unamba.refindcampus.dto.request.RequestUsuarioPerfilUpdate;
import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario;

@Service
public class BusinessUsuario {

	private final RepositoryUsuario repositoryUsuario;

	public BusinessUsuario(RepositoryUsuario repositoryUsuario) {
		this.repositoryUsuario = repositoryUsuario;
	}

	public List<EntityUsuario> getAll(EnumRolUsuario rol, EnumEstadoUsuario estado) {
		return repositoryUsuario.findAllByFilters(rol, estado);
	}

	public EntityUsuario getById(Long id) {
		return repositoryUsuario.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
	}

	public EntityUsuario getByKeycloakId(String keycloakId) {
		return repositoryUsuario.findByKeycloakId(keycloakId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
	}

	@Transactional
	public EntityUsuario create(RequestUsuarioCreate request) {
		if (repositoryUsuario.existsByKeycloakId(request.getKeycloakId())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese keycloakId");
		}
		if (repositoryUsuario.existsByEmail(request.getEmail())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese email");
		}
		EntityUsuario entity = new EntityUsuario();
		entity.setKeycloakId(request.getKeycloakId().trim());
		entity.setNombre(request.getNombre().trim());
		entity.setApellido(request.getApellido().trim());
		entity.setEmail(request.getEmail().trim());
		entity.setTelefono(request.getTelefono());
		entity.setRol(EnumRolUsuario.ESTUDIANTE);
		entity.setEstado(EnumEstadoUsuario.ACTIVO);
		LocalDateTime now = LocalDateTime.now();
		entity.setFechaRegistro(now);
		entity.setFechaActualizacion(now);
		return repositoryUsuario.save(entity);
	}

	@Transactional
	public EntityUsuario updateProfile(Long id, RequestUsuarioPerfilUpdate request, Jwt jwt) {
		EntityUsuario entity = getById(id);
		if (!isAdmin(jwt) && !entity.getKeycloakId().equals(jwt.getSubject())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puede modificar el perfil de otro usuario");
		}
		if (!entity.getEmail().equals(request.getEmail())
				&& repositoryUsuario.existsByEmail(request.getEmail())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese email");
		}
		entity.setNombre(request.getNombre().trim());
		entity.setApellido(request.getApellido().trim());
		entity.setEmail(request.getEmail().trim());
		entity.setTelefono(request.getTelefono());
		entity.setFechaActualizacion(LocalDateTime.now());
		return repositoryUsuario.save(entity);
	}

	@Transactional
	public EntityUsuario updateEstado(Long id, RequestUsuarioEstadoPatch request) {
		EntityUsuario entity = getById(id);
		entity.setEstado(request.getEstado());
		entity.setFechaActualizacion(LocalDateTime.now());
		return repositoryUsuario.save(entity);
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public EntityUsuario getOrCreateFromJwt(Jwt jwt) {
		String keycloakId = jwt.getSubject();
		if (keycloakId == null || keycloakId.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identidad sin identificador");
		}
		EntityUsuario entity = repositoryUsuario.findByKeycloakId(keycloakId)
				.orElseGet(() -> createLocalProfile(jwt, keycloakId));
		return sincronizarRol(entity, jwt);
	}

	/**
	 * Keycloak es la unica fuente de autoridad. El rol local solo se conserva como
	 * dato de consulta y se actualiza cuando difiere del token.
	 */
	private EntityUsuario sincronizarRol(EntityUsuario entity, Jwt jwt) {
		EnumRolUsuario rolKeycloak = mapRole(jwt);
		if (entity.getRol() == rolKeycloak) {
			return entity;
		}
		entity.setRol(rolKeycloak);
		entity.setFechaActualizacion(LocalDateTime.now());
		return repositoryUsuario.save(entity);
	}

	private EntityUsuario createLocalProfile(Jwt jwt, String keycloakId) {
		EntityUsuario entity = new EntityUsuario();
		entity.setKeycloakId(keycloakId);
		String givenName = jwt.getClaimAsString("given_name");
		String familyName = jwt.getClaimAsString("family_name");
		String preferredUsername = jwt.getClaimAsString("preferred_username");
		String email = jwt.getClaimAsString("email");
		String telefono = claimAsString(jwt, "telefono");
		if (telefono == null || telefono.isBlank()) {
			telefono = claimAsString(jwt, "phone_number");
		}

		if (givenName != null && !givenName.isBlank()) {
			entity.setNombre(givenName);
		} else if (preferredUsername != null && !preferredUsername.isBlank()) {
			entity.setNombre(preferredUsername);
		} else {
			entity.setNombre("Usuario");
		}

		if (familyName != null && !familyName.isBlank()) {
			entity.setApellido(familyName);
		} else {
			entity.setApellido("Keycloak");
		}

		if (email != null && !email.isBlank()) {
			entity.setEmail(email);
		} else {
			entity.setEmail(keycloakId + "@keycloak.local");
		}

		if (telefono != null && !telefono.isBlank()) {
			entity.setTelefono(telefono.trim());
		}

		entity.setRol(mapRole(jwt));
		entity.setEstado(EnumEstadoUsuario.ACTIVO);
		LocalDateTime now = LocalDateTime.now();
		entity.setFechaRegistro(now);
		entity.setFechaActualizacion(now);
		try {
			return repositoryUsuario.saveAndFlush(entity);
		} catch (DataIntegrityViolationException ex) {
			// La transacción de inserción ya se revirtió. Solo el mismo sub puede reutilizar el perfil.
			return repositoryUsuario.findByKeycloakId(keycloakId).orElseThrow(() -> ex);
		}
	}

	private EnumRolUsuario mapRole(Jwt jwt) {
		Object realmAccessClaim = jwt.getClaim("realm_access");
		if (realmAccessClaim instanceof Map<?, ?> realmAccess) {
			Object rolesClaim = realmAccess.get("roles");
			if (rolesClaim instanceof List<?> roles && roles.contains("ADMIN")) {
				return EnumRolUsuario.ADMIN;
			}
		}
		return EnumRolUsuario.ESTUDIANTE;
	}

	boolean isAdmin(Jwt jwt) {
		Object realmAccessClaim = jwt.getClaim("realm_access");
		if (realmAccessClaim instanceof Map<?, ?> realmAccess) {
			Object rolesClaim = realmAccess.get("roles");
			if (rolesClaim instanceof List<?> roles) {
				return roles.contains("ADMIN");
			}
		}
		return false;
	}

	private String claimAsString(Jwt jwt, String claimName) {
		String value = jwt.getClaimAsString(claimName);
		if (value != null) {
			return value;
		}
		Object claim = jwt.getClaim(claimName);
		return claim == null ? null : String.valueOf(claim);
	}

	@Transactional
	public void delete(Long id) {
		EntityUsuario entity = getById(id);
		try {
			repositoryUsuario.delete(entity);
		} catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"No se puede eliminar el usuario porque tiene registros asociados");
		}
	}
}
