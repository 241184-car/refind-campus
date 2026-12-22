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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import pe.edu.unamba.refindcampus.business.BusinessCoincidencia;
import pe.edu.unamba.refindcampus.dto.request.RequestCoincidenciaCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestCoincidenciaEstadoPatch;
import pe.edu.unamba.refindcampus.dto.request.RequestCoincidenciaUpdate;
import pe.edu.unamba.refindcampus.dto.response.ResponseCoincidencia;
import pe.edu.unamba.refindcampus.entity.EntityCoincidencia;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoCoincidencia;

@Tag(name = "Coincidencias")
@RestController
@RequestMapping(value = "/api/coincidencias", produces = MediaType.APPLICATION_JSON_VALUE)
public class CoincidenciaController {

	private final BusinessCoincidencia businessCoincidencia;

	public CoincidenciaController(BusinessCoincidencia businessCoincidencia) {
		this.businessCoincidencia = businessCoincidencia;
	}

	@Operation(operationId = "listarCoincidencias", summary = "Listar coincidencias por estado u objeto", description = "Requiere autenticación.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@GetMapping
	public ResponseEntity<List<ResponseCoincidencia>> getAll(
			@RequestParam(required = false) EnumEstadoCoincidencia estado,
			@RequestParam(required = false) Long objetoPerdidoId,
			@RequestParam(required = false) Long objetoEncontradoId) {
		List<ResponseCoincidencia> list = businessCoincidencia.getAll(estado, objetoPerdidoId, objetoEncontradoId).stream()
				.map(this::toResponse).toList();
		return ResponseEntity.ok(list);
	}

	@Operation(operationId = "obtenerCoincidencia", summary = "Consultar una coincidencia", description = "Requiere autenticación.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@GetMapping("/{id}")
	public ResponseEntity<ResponseCoincidencia> getById(@PathVariable Long id) {
		return ResponseEntity.ok(toResponse(businessCoincidencia.getById(id)));
	}

	@Operation(operationId = "crearCoincidencia", summary = "Proponer una coincidencia", description = "Requiere autenticación.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "201", description = "Registro creado", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@PostMapping
	public ResponseEntity<ResponseCoincidencia> create(@Valid @RequestBody RequestCoincidenciaCreate request) {
		EntityCoincidencia created = businessCoincidencia.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
	}

	@Operation(operationId = "actualizarCoincidencia", summary = "Actualizar puntaje y estado de una coincidencia", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ResponseCoincidencia> update(@PathVariable Long id,
			@Valid @RequestBody RequestCoincidenciaUpdate request) {
		EntityCoincidencia updated = businessCoincidencia.update(id, request);
		return ResponseEntity.ok(toResponse(updated));
	}

	@Operation(operationId = "actualizarEstadoCoincidencia", summary = "Confirmar o rechazar una coincidencia", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@PatchMapping("/{id}/estado")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ResponseCoincidencia> updateEstado(@PathVariable Long id,
			@Valid @RequestBody RequestCoincidenciaEstadoPatch request) {
		EntityCoincidencia updated = businessCoincidencia.updateEstado(id, request);
		return ResponseEntity.ok(toResponse(updated));
	}

	@Operation(operationId = "eliminarCoincidencia", summary = "Eliminar una coincidencia", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "204", description = "Registro eliminado", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		businessCoincidencia.delete(id);
		return ResponseEntity.noContent().build();
	}

	private ResponseCoincidencia toResponse(EntityCoincidencia entity) {
		ResponseCoincidencia response = new ResponseCoincidencia();
		response.setId(entity.getId());
		response.setObjetoPerdidoId(entity.getObjetoPerdidoId());
		response.setObjetoEncontradoId(entity.getObjetoEncontradoId());
		response.setPuntaje(entity.getPuntaje());
		response.setEstado(entity.getEstado());
		response.setFechaDeteccion(entity.getFechaDeteccion());
		response.setFechaResolucion(entity.getFechaResolucion());
		return response;
	}
}
