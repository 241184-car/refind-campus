package pe.edu.unamba.refindcampus.controller;

import static pe.edu.unamba.refindcampus.config.OpenApiConfig.BEARER_AUTH;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.dto.request.RequestReclamacionCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestReclamacionResolver;
import pe.edu.unamba.refindcampus.dto.response.ResponseReclamacion;
import pe.edu.unamba.refindcampus.entity.EntityReclamacion;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoReclamacion;

@Tag(name = "Reclamaciones")
@RestController
@RequestMapping(value = "/api/reclamaciones", produces = MediaType.APPLICATION_JSON_VALUE)
public class ReclamacionController {

	private final BusinessReclamacion businessReclamacion;

	public ReclamacionController(BusinessReclamacion businessReclamacion) {
		this.businessReclamacion = businessReclamacion;
	}

	@Operation(operationId = "listarReclamaciones", summary = "Listar reclamaciones propias o todas como ADMIN", description = "Requiere autenticación.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@GetMapping
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<List<ResponseReclamacion>> getAll(
			@RequestParam(required = false) EnumEstadoReclamacion estado,
			@RequestParam(required = false) Long usuarioId,
			@RequestParam(required = false) Long objetoId,
			@AuthenticationPrincipal Jwt jwt) {
		List<ResponseReclamacion> list = businessReclamacion.getAll(estado, usuarioId, objetoId, jwt).stream()
				.map(this::toResponse).toList();
		return ResponseEntity.ok(list);
	}

	@Operation(operationId = "obtenerReclamacion", summary = "Consultar reclamación propia o como ADMIN", description = "Requiere autenticación.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@GetMapping("/{id}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ResponseReclamacion> getById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
		EntityReclamacion entity = businessReclamacion.getById(id, jwt);
		return ResponseEntity.ok(toResponse(entity));
	}

	@Operation(operationId = "listarReclamacionesPorUsuario", summary = "Consultar reclamaciones por usuario", description = "Requiere autenticación.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@GetMapping("/usuario/{usuarioId}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<List<ResponseReclamacion>> getByUsuario(@PathVariable Long usuarioId, @AuthenticationPrincipal Jwt jwt) {
		List<ResponseReclamacion> list = businessReclamacion.getByUsuario(usuarioId, jwt).stream().map(this::toResponse).toList();
		return ResponseEntity.ok(list);
	}

	@Operation(operationId = "listarReclamacionesPorObjeto", summary = "Consultar reclamaciones por objeto", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@GetMapping("/objeto/{objetoId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<List<ResponseReclamacion>> getByObjeto(@PathVariable Long objetoId) {
		List<ResponseReclamacion> list = businessReclamacion.getByObjeto(objetoId).stream().map(this::toResponse).toList();
		return ResponseEntity.ok(list);
	}

	@Operation(operationId = "crearReclamacion", summary = "Registrar una reclamación a nombre del usuario autenticado", description = "Requiere autenticación.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "201", description = "Registro creado", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@PostMapping
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ResponseReclamacion> create(@Valid @RequestBody RequestReclamacionCreate request, @AuthenticationPrincipal Jwt jwt) {
		EntityReclamacion created = businessReclamacion.create(request, jwt);
		return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
	}

	@Operation(operationId = "resolverReclamacion", summary = "Resolver una reclamación pendiente", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@PatchMapping("/{id}/resolver")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ResponseReclamacion> resolver(@PathVariable Long id,
			@Valid @RequestBody RequestReclamacionResolver request) {
		EntityReclamacion resolved = businessReclamacion.resolver(id, request);
		return ResponseEntity.ok(toResponse(resolved));
	}

	@Operation(operationId = "eliminarReclamacion", summary = "Eliminar una reclamación pendiente", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "204", description = "Registro eliminado", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		businessReclamacion.delete(id);
		return ResponseEntity.noContent().build();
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
