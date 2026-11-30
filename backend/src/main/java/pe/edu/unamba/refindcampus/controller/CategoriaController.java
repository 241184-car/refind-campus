package pe.edu.unamba.refindcampus.controller;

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
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import pe.edu.unamba.refindcampus.business.BusinessCategoria;
import pe.edu.unamba.refindcampus.dto.request.RequestCategoriaCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestCategoriaPatch;
import pe.edu.unamba.refindcampus.dto.request.RequestCategoriaUpdate;
import pe.edu.unamba.refindcampus.dto.response.ResponseCategoria;
import pe.edu.unamba.refindcampus.entity.EntityCategoria;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

	private final BusinessCategoria businessCategoria;

	public CategoriaController(BusinessCategoria businessCategoria) {
		this.businessCategoria = businessCategoria;
	}

	@GetMapping
	public ResponseEntity<List<ResponseCategoria>> getAll() {
		List<ResponseCategoria> list = businessCategoria.getAll().stream().map(this::toResponse).toList();
		return ResponseEntity.ok(list);
	}

	@GetMapping("/{id}")
	public ResponseEntity<ResponseCategoria> getById(@PathVariable Long id) {
		EntityCategoria entity = businessCategoria.getById(id);
		return ResponseEntity.ok(toResponse(entity));
	}

	@PostMapping
	public ResponseEntity<ResponseCategoria> create(@Valid @RequestBody RequestCategoriaCreate request) {
		EntityCategoria created = businessCategoria.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
	}

	@PutMapping("/{id}")
	public ResponseEntity<ResponseCategoria> update(@PathVariable Long id,
			@Valid @RequestBody RequestCategoriaUpdate request) {
		EntityCategoria updated = businessCategoria.update(id, request);
		return ResponseEntity.ok(toResponse(updated));
	}

	@PatchMapping("/{id}")
	public ResponseEntity<ResponseCategoria> patch(@PathVariable Long id,
			@Valid @RequestBody RequestCategoriaPatch request) {
		EntityCategoria updated = businessCategoria.patch(id, request);
		return ResponseEntity.ok(toResponse(updated));
	}

	@DeleteMapping("/{id}")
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
