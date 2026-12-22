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
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import pe.edu.unamba.refindcampus.business.BusinessCategoria;
import pe.edu.unamba.refindcampus.dto.request.RequestCategoriaCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestCategoriaPatch;
import pe.edu.unamba.refindcampus.dto.request.RequestCategoriaUpdate;
import pe.edu.unamba.refindcampus.dto.response.ResponseCategoria;
import pe.edu.unamba.refindcampus.entity.EntityCategoria;

@Tag(name = "Categorias")
@RestController
@RequestMapping(value = "/api/categorias", produces = MediaType.APPLICATION_JSON_VALUE)
public class CategoriaController {

	private final BusinessCategoria businessCategoria;

	public CategoriaController(BusinessCategoria businessCategoria) {
		this.businessCategoria = businessCategoria;
	}

	@Operation(operationId = "listarCategorias", summary = "Listar categorías")
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@GetMapping
	public ResponseEntity<List<ResponseCategoria>> getAll() {
		List<ResponseCategoria> list = businessCategoria.getAll().stream().map(this::toResponse).toList();
		return ResponseEntity.ok(list);
	}

	@Operation(operationId = "obtenerCategoria", summary = "Consultar una categoría")
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@GetMapping("/{id}")
	public ResponseEntity<ResponseCategoria> getById(@PathVariable Long id) {
		EntityCategoria entity = businessCategoria.getById(id);
		return ResponseEntity.ok(toResponse(entity));
	}

	@Operation(operationId = "crearCategoria", summary = "Crear categoría", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "201", description = "Registro creado", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ResponseCategoria> create(@Valid @RequestBody RequestCategoriaCreate request) {
		EntityCategoria created = businessCategoria.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
	}

	@Operation(operationId = "actualizarCategoria", summary = "Editar categoría", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ResponseCategoria> update(@PathVariable Long id,
			@Valid @RequestBody RequestCategoriaUpdate request) {
		EntityCategoria updated = businessCategoria.update(id, request);
		return ResponseEntity.ok(toResponse(updated));
	}

	@Operation(operationId = "actualizarParcialCategoria", summary = "Modificar o activar y desactivar categoría", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "200", description = "Operación correcta", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "Solicitud no válida", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@PatchMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ResponseCategoria> patch(@PathVariable Long id,
			@Valid @RequestBody RequestCategoriaPatch request) {
		EntityCategoria updated = businessCategoria.patch(id, request);
		return ResponseEntity.ok(toResponse(updated));
	}

	@Operation(operationId = "eliminarCategoria", summary = "Eliminar categoría sin objetos asociados", description = "Requiere ADMIN.",
			security = @SecurityRequirement(name = BEARER_AUTH))
	@ApiResponse(responseCode = "204", description = "Registro eliminado", content = @Content)
	@ApiResponse(responseCode = "401", description = "JWT ausente o no válido", content = @Content)
	@ApiResponse(responseCode = "403", description = "Rol o propiedad insuficiente", content = @Content)
	@ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflicto con el estado o con datos existentes", content = @Content)
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		businessCategoria.delete(id);
		return ResponseEntity.noContent().build();
	}

	private ResponseCategoria toResponse(EntityCategoria entity) {
		ResponseCategoria response = new ResponseCategoria();
		response.setId(entity.getId());
		response.setNombre(entity.getNombre());
		response.setDescripcion(entity.getDescripcion());
		response.setActivo(entity.getActivo());
		response.setFechaCreacion(entity.getFechaCreacion());
		return response;
	}
}
