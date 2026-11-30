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

@RestController
@RequestMapping("/api/coincidencias")
public class CoincidenciaController {

	private final BusinessCoincidencia businessCoincidencia;

	public CoincidenciaController(BusinessCoincidencia businessCoincidencia) {
		this.businessCoincidencia = businessCoincidencia;
	}

	@GetMapping
	public ResponseEntity<List<ResponseCoincidencia>> getAll(
			@RequestParam(required = false) EnumEstadoCoincidencia estado,
			@RequestParam(required = false) Long objetoPerdidoId,
			@RequestParam(required = false) Long objetoEncontradoId) {
		List<ResponseCoincidencia> list = businessCoincidencia.getAll(estado, objetoPerdidoId, objetoEncontradoId).stream()
				.map(this::toResponse).toList();
		return ResponseEntity.ok(list);
	}

	@GetMapping("/{id}")
	public ResponseEntity<ResponseCoincidencia> getById(@PathVariable Long id) {
		return ResponseEntity.ok(toResponse(businessCoincidencia.getById(id)));
	}

	@PostMapping
	public ResponseEntity<ResponseCoincidencia> create(@Valid @RequestBody RequestCoincidenciaCreate request) {
		EntityCoincidencia created = businessCoincidencia.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
	}

	@PutMapping("/{id}")
	public ResponseEntity<ResponseCoincidencia> update(@PathVariable Long id,
			@Valid @RequestBody RequestCoincidenciaUpdate request) {
		EntityCoincidencia updated = businessCoincidencia.update(id, request);
		return ResponseEntity.ok(toResponse(updated));
	}

	@PatchMapping("/{id}/estado")
	public ResponseEntity<ResponseCoincidencia> updateEstado(@PathVariable Long id,
			@Valid @RequestBody RequestCoincidenciaEstadoPatch request) {
		EntityCoincidencia updated = businessCoincidencia.updateEstado(id, request);
		return ResponseEntity.ok(toResponse(updated));
	}

	@DeleteMapping("/{id}")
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
