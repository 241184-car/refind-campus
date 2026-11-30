package pe.edu.unamba.refindcampus.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import pe.edu.unamba.refindcampus.business.BusinessReclamacion;
import pe.edu.unamba.refindcampus.business.BusinessUsuario;
import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.dto.request.RequestReclamacionCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestReclamacionResolver;
import pe.edu.unamba.refindcampus.dto.response.ResponseReclamacion;
import pe.edu.unamba.refindcampus.entity.EntityReclamacion;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoReclamacion;

@RestController
@RequestMapping("/api/reclamaciones")
public class ReclamacionController {

	private final BusinessReclamacion businessReclamacion;
	private final BusinessUsuario businessUsuario;

	public ReclamacionController(BusinessReclamacion businessReclamacion, BusinessUsuario businessUsuario) {
		this.businessReclamacion = businessReclamacion;
		this.businessUsuario = businessUsuario;
	}

	@GetMapping
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<List<ResponseReclamacion>> getAll(
			@RequestParam(required = false) EnumEstadoReclamacion estado,
			@RequestParam(required = false) Long usuarioId,
			@RequestParam(required = false) Long objetoId,
			@AuthenticationPrincipal Jwt jwt) {
		Long effectiveUsuarioId = usuarioId;
		if (!isAdmin(jwt)) {
			effectiveUsuarioId = businessUsuario.getOrCreateFromJwt(jwt).getId();
		}
		List<ResponseReclamacion> list = businessReclamacion.getAll(estado, effectiveUsuarioId, objetoId).stream()
				.map(this::toResponse).toList();
		return ResponseEntity.ok(list);
	}

	@GetMapping("/{id}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ResponseReclamacion> getById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
		EntityReclamacion entity = businessReclamacion.getById(id);
		if (!isAdmin(jwt) && !entity.getUsuarioId().equals(businessUsuario.getOrCreateFromJwt(jwt).getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puede consultar reclamaciones de otro usuario");
		}
		return ResponseEntity.ok(toResponse(entity));
	}

	@GetMapping("/usuario/{usuarioId}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<List<ResponseReclamacion>> getByUsuario(@PathVariable Long usuarioId, @AuthenticationPrincipal Jwt jwt) {
		if (!isAdmin(jwt) && !usuarioId.equals(businessUsuario.getOrCreateFromJwt(jwt).getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puede consultar reclamaciones de otro usuario");
		}
		List<ResponseReclamacion> list = businessReclamacion.getByUsuario(usuarioId).stream().map(this::toResponse).toList();
		return ResponseEntity.ok(list);
	}

	@GetMapping("/objeto/{objetoId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<List<ResponseReclamacion>> getByObjeto(@PathVariable Long objetoId) {
		List<ResponseReclamacion> list = businessReclamacion.getByObjeto(objetoId).stream().map(this::toResponse).toList();
		return ResponseEntity.ok(list);
	}

	@PostMapping
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ResponseReclamacion> create(@Valid @RequestBody RequestReclamacionCreate request, @AuthenticationPrincipal Jwt jwt) {
		request.setUsuarioId(businessUsuario.getOrCreateFromJwt(jwt).getId());
		EntityReclamacion created = businessReclamacion.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
	}

	@PatchMapping("/{id}/resolver")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ResponseReclamacion> resolver(@PathVariable Long id,
			@Valid @RequestBody RequestReclamacionResolver request) {
		EntityReclamacion resolved = businessReclamacion.resolver(id, request);
		return ResponseEntity.ok(toResponse(resolved));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		businessReclamacion.delete(id);
		return ResponseEntity.noContent().build();
	}

	private boolean isAdmin(Jwt jwt) {
		Object realmAccessClaim = jwt.getClaim("realm_access");
		if (realmAccessClaim instanceof java.util.Map<?, ?> realmAccess) {
			Object rolesClaim = realmAccess.get("roles");
			if (rolesClaim instanceof java.util.List<?> roles) {
				return roles.contains("ADMIN");
			}
		}
		return false;
	}

	private ResponseReclamacion toResponse(EntityReclamacion entity) {
		ResponseReclamacion response = new ResponseReclamacion();
		response.setId(entity.getId());
		response.setObjetoId(entity.getObjetoId());
		response.setUsuarioId(entity.getUsuarioId());
		response.setMensaje(entity.getMensaje());
		response.setEstado(entity.getEstado());
		response.setFechaReclamacion(entity.getFechaReclamacion());
		response.setFechaResolucion(entity.getFechaResolucion());
		response.setObservacionResolucion(entity.getObservacionResolucion());
		return response;
	}
}
