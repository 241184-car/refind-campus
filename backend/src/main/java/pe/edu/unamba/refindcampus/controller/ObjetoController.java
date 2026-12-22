package pe.edu.unamba.refindcampus.controller;

import static pe.edu.unamba.refindcampus.config.OpenApiConfig.BEARER_AUTH;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import pe.edu.unamba.refindcampus.business.BusinessObjeto;
import pe.edu.unamba.refindcampus.dto.request.RequestObjetoCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestObjetoPatch;
import pe.edu.unamba.refindcampus.dto.request.RequestObjetoUpdate;
import pe.edu.unamba.refindcampus.dto.response.ResponseObjeto;
import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@Tag(name = "Objetos")
@RestController
@RequestMapping(value = "/api/objetos", produces = MediaType.APPLICATION_JSON_VALUE)
public class ObjetoController {

	private final BusinessObjeto businessObjeto;

	public ObjetoController(BusinessObjeto businessObjeto) {
		this.businessObjeto = businessObjeto;
	}

	@Operation(operationId = "listarObjetos", summary = "Listar objetos por categoría, tipo o estado")
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@GetMapping
	public ResponseEntity<List<ResponseObjeto>> getAll(
			@RequestParam(required = false) Long categoriaId,
			@RequestParam(required = false) EnumTipoObjeto tipo,
			@RequestParam(required = false) EnumEstadoObjeto estado,
			@Parameter(description = "Texto contenido en el título o la descripción")
			@RequestParam(name = "q", required = false) String texto) {
		List<ResponseObjeto> list = businessObjeto.getAll(categoriaId, tipo, estado, texto).stream()
				.map(this::toResponse).toList();
		return ResponseEntity.ok(list);
	}

	@Operation(operationId = "buscarObjetos", summary = "Buscar objetos con filtros, paginación y orden")
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@GetMapping("/buscar")
	public ResponseEntity<Page<ResponseObjeto>> search(
			@RequestParam(required = false) Long categoriaId,
			@RequestParam(required = false) EnumTipoObjeto tipo,
			@RequestParam(required = false) EnumEstadoObjeto estado,
			@Parameter(description = "Texto contenido en el título o la descripción")
			@RequestParam(name = "q", required = false) String texto,
			@Parameter(description = "Índice de página desde cero") @RequestParam(defaultValue = "0") int page,
			@Parameter(description = "Número de objetos por página") @RequestParam(defaultValue = "10") int size,
			@Parameter(description = "Campo y dirección separados por coma, por ejemplo id,asc")
			@RequestParam(defaultValue = "id,asc") String sort) {
		org.springframework.data.domain.Pageable pageable = PageRequest.of(page, size, parseSort(sort));
		Page<EntityObjeto> result = businessObjeto.search(categoriaId, tipo, estado, texto, pageable);
		return ResponseEntity.ok(result.map(this::toResponse));
	}

	@Operation(operationId = "obtenerObjeto", summary = "Consultar un objeto")
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@GetMapping("/{id}")
	public ResponseEntity<ResponseObjeto> getById(@PathVariable Long id) {
		EntityObjeto entity = businessObjeto.getById(id);
		return ResponseEntity.ok(toResponse(entity));
	}

	@Operation(operationId = "crearObjeto", summary = "Registrar objeto a nombre del usuario autenticado", description = "Requiere autenticación.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "201", description = "Registro creado", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@PostMapping
	public ResponseEntity<ResponseObjeto> create(@Valid @RequestBody RequestObjetoCreate request,
			@Parameter(hidden = true) JwtAuthenticationToken authentication) {
		EntityObjeto created = businessObjeto.create(request, authentication);
		return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
	}

	@Operation(operationId = "actualizarObjeto", summary = "Editar un objeto propio o administrado", description = "Requiere ser propietario o ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@PutMapping("/{id}")
	public ResponseEntity<ResponseObjeto> update(@PathVariable Long id,
			@Valid @RequestBody RequestObjetoUpdate request, @Parameter(hidden = true) JwtAuthenticationToken authentication) {
		EntityObjeto updated = businessObjeto.update(id, request, authentication);
		return ResponseEntity.ok(toResponse(updated));
	}

	@Operation(operationId = "actualizarParcialObjeto", summary = "Modificar campos de un objeto propio o administrado", description = "Requiere ser propietario o ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@PatchMapping("/{id}")
	public ResponseEntity<ResponseObjeto> patch(@PathVariable Long id,
			@Valid @RequestBody RequestObjetoPatch request, @Parameter(hidden = true) JwtAuthenticationToken authentication) {
		EntityObjeto updated = businessObjeto.patch(id, request, authentication);
		return ResponseEntity.ok(toResponse(updated));
	}

	@Operation(operationId = "eliminarObjeto", summary = "Eliminar un objeto propio o administrado sin historial", description = "Requiere ser propietario o ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "204", description = "Registro eliminado", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id, @Parameter(hidden = true) JwtAuthenticationToken authentication) {
		businessObjeto.delete(id, authentication);
		return ResponseEntity.noContent().build();
	}

	private Sort parseSort(String sort) {
		if (sort == null || sort.isBlank()) {
			return Sort.by("id").ascending();
		}
		String[] parts = sort.split(",");
		String property = parts[0].trim();
		Sort.Direction direction = parts.length > 1 && parts[1].trim().equalsIgnoreCase("desc")
				? Sort.Direction.DESC
				: Sort.Direction.ASC;
		return Sort.by(direction, property);
	}

	private ResponseObjeto toResponse(EntityObjeto entity) {
		ResponseObjeto response = new ResponseObjeto();
		response.setId(entity.getId());
		response.setTitulo(entity.getTitulo());
		response.setDescripcion(entity.getDescripcion());
		response.setTipo(entity.getTipo() == null ? null : entity.getTipo().name());
		response.setCategoriaId(entity.getCategoriaId());
		response.setUsuarioId(entity.getUsuarioId());
		response.setFechaEvento(entity.getFechaEvento());
		response.setLugar(entity.getLugar());
		response.setEstado(entity.getEstado() == null ? null : entity.getEstado().name());
		response.setImagenUrl(entity.getImagenUrl());
		response.setFechaRegistro(entity.getFechaRegistro());
		response.setFechaActualizacion(entity.getFechaActualizacion());
		return response;
	}
}
