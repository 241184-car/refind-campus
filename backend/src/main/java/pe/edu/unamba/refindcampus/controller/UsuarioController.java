package pe.edu.unamba.refindcampus.controller;

import static pe.edu.unamba.refindcampus.config.OpenApiConfig.BEARER_AUTH;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import pe.edu.unamba.refindcampus.business.BusinessUsuario;
import pe.edu.unamba.refindcampus.dto.request.RequestUsuarioCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestUsuarioEstadoPatch;
import pe.edu.unamba.refindcampus.dto.request.RequestUsuarioPerfilUpdate;
import pe.edu.unamba.refindcampus.dto.request.RequestUsuarioRolPatch;
import pe.edu.unamba.refindcampus.dto.response.ResponseUsuario;
import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario;

@Tag(name = "Usuarios")
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

	private final BusinessUsuario businessUsuario;

	public UsuarioController(BusinessUsuario businessUsuario) {
		this.businessUsuario = businessUsuario;
	}

	@Operation(summary = "Consultar o inicializar el perfil asociado al JWT", description = "Requiere autenticación.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@GetMapping("/me")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ResponseUsuario> me(@AuthenticationPrincipal Jwt jwt) {
		return ResponseEntity.ok(toResponse(businessUsuario.getOrCreateFromJwt(jwt)));
	}

	@Operation(summary = "Listar usuarios por rol o estado", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<List<ResponseUsuario>> getAll(
			@RequestParam(required = false) EnumRolUsuario rol,
			@RequestParam(required = false) EnumEstadoUsuario estado) {
		List<ResponseUsuario> list = businessUsuario.getAll(rol, estado).stream().map(this::toResponse).toList();
		return ResponseEntity.ok(list);
	}

	@Operation(summary = "Consultar usuario por ID local", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@GetMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ResponseUsuario> getById(@PathVariable Long id) {
		return ResponseEntity.ok(toResponse(businessUsuario.getById(id)));
	}

	@Operation(summary = "Buscar usuario por ID de Keycloak", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@GetMapping("/keycloak/{keycloakId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ResponseUsuario> getByKeycloakId(@PathVariable String keycloakId) {
		return ResponseEntity.ok(toResponse(businessUsuario.getByKeycloakId(keycloakId)));
	}

	@Operation(summary = "Crear un perfil local", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "201", description = "Registro creado", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ResponseUsuario> create(@Valid @RequestBody RequestUsuarioCreate request) {
		EntityUsuario created = businessUsuario.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
	}

	@Operation(summary = "Editar los datos de un perfil", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@PutMapping("/{id}/perfil")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ResponseUsuario> updateProfile(@PathVariable Long id,
			@Valid @RequestBody RequestUsuarioPerfilUpdate request, @AuthenticationPrincipal Jwt jwt) {
		EntityUsuario updated = businessUsuario.updateProfile(id, request, jwt);
		return ResponseEntity.ok(toResponse(updated));
	}

	@Operation(summary = "Cambiar el estado local de un usuario", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@PatchMapping("/{id}/estado")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ResponseUsuario> updateEstado(@PathVariable Long id,
			@Valid @RequestBody RequestUsuarioEstadoPatch request) {
		EntityUsuario updated = businessUsuario.updateEstado(id, request);
		return ResponseEntity.ok(toResponse(updated));
	}

	@Operation(summary = "Cambiar el rol local de un usuario", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@PatchMapping("/{id}/rol")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ResponseUsuario> updateRol(@PathVariable Long id,
			@Valid @RequestBody RequestUsuarioRolPatch request) {
		EntityUsuario updated = businessUsuario.updateRol(id, request);
		return ResponseEntity.ok(toResponse(updated));
	}

	@Operation(summary = "Eliminar un perfil local", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "204", description = "Registro eliminado", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		businessUsuario.delete(id);
		return ResponseEntity.noContent().build();
	}

	private ResponseUsuario toResponse(EntityUsuario entity) {
		ResponseUsuario response = new ResponseUsuario();
		response.setId(entity.getId());
		response.setKeycloakId(entity.getKeycloakId());
		response.setNombre(entity.getNombre());
		response.setApellido(entity.getApellido());
		response.setEmail(entity.getEmail());
		response.setTelefono(entity.getTelefono());
		response.setRol(entity.getRol());
		response.setEstado(entity.getEstado());
		response.setFechaRegistro(entity.getFechaRegistro());
		response.setFechaActualizacion(entity.getFechaActualizacion());
		return response;
	}
}
