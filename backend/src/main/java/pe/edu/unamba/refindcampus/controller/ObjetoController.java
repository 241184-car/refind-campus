package pe.edu.unamba.refindcampus.controller;

import java.util.ArrayList;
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

@RestController
@RequestMapping("/api/objetos")
public class ObjetoController {

	private final BusinessObjeto businessObjeto;

	public ObjetoController(BusinessObjeto businessObjeto) {
		this.businessObjeto = businessObjeto;
	}

	@GetMapping
	public ResponseEntity<List<ResponseObjeto>> getAll(
			@RequestParam(required = false) Long categoriaId,
			@RequestParam(required = false) EnumTipoObjeto tipo,
			@RequestParam(required = false) EnumEstadoObjeto estado) {
		List<ResponseObjeto> list = businessObjeto.getAll(categoriaId, tipo, estado).stream()
				.map(this::toResponse).toList();
		return ResponseEntity.ok(list);
	}

	@GetMapping("/buscar")
	public ResponseEntity<Page<ResponseObjeto>> search(
			@RequestParam(required = false) Long categoriaId,
			@RequestParam(required = false) EnumTipoObjeto tipo,
			@RequestParam(required = false) EnumEstadoObjeto estado,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "id,asc") String sort) {
		org.springframework.data.domain.Pageable pageable = PageRequest.of(page, size, parseSort(sort));
		Page<EntityObjeto> result = businessObjeto.search(categoriaId, tipo, estado, pageable);
		return ResponseEntity.ok(result.map(this::toResponse));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ResponseObjeto> getById(@PathVariable Long id) {
		EntityObjeto entity = businessObjeto.getById(id);
		return ResponseEntity.ok(toResponse(entity));
	}

	@PostMapping
	public ResponseEntity<ResponseObjeto> create(@Valid @RequestBody RequestObjetoCreate request) {
		EntityObjeto created = businessObjeto.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
	}

	@PutMapping("/{id}")
	public ResponseEntity<ResponseObjeto> update(@PathVariable Long id,
			@Valid @RequestBody RequestObjetoUpdate request) {
		EntityObjeto updated = businessObjeto.update(id, request);
		return ResponseEntity.ok(toResponse(updated));
	}

	@PatchMapping("/{id}")
	public ResponseEntity<ResponseObjeto> patch(@PathVariable Long id,
			@Valid @RequestBody RequestObjetoPatch request) {
		EntityObjeto updated = businessObjeto.patch(id, request);
		return ResponseEntity.ok(toResponse(updated));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		businessObjeto.delete(id);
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
