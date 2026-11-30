package pe.edu.unamba.refindcampus.business;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.dto.request.RequestCoincidenciaCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestCoincidenciaEstadoPatch;
import pe.edu.unamba.refindcampus.dto.request.RequestCoincidenciaUpdate;
import pe.edu.unamba.refindcampus.entity.EntityCoincidencia;
import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.repository.RepositoryCoincidencia;
import pe.edu.unamba.refindcampus.repository.RepositoryObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoCoincidencia;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@Service
public class BusinessCoincidencia {

	private final RepositoryCoincidencia repositoryCoincidencia;
	private final RepositoryObjeto repositoryObjeto;

	public BusinessCoincidencia(RepositoryCoincidencia repositoryCoincidencia, RepositoryObjeto repositoryObjeto) {
		this.repositoryCoincidencia = repositoryCoincidencia;
		this.repositoryObjeto = repositoryObjeto;
	}

	public List<EntityCoincidencia> getAll(EnumEstadoCoincidencia estado, Long objetoPerdidoId, Long objetoEncontradoId) {
		return repositoryCoincidencia.findAllByFilters(estado, objetoPerdidoId, objetoEncontradoId);
	}

	public EntityCoincidencia getById(Long id) {
		return repositoryCoincidencia.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Coincidencia no encontrada"));
	}

	@Transactional
	public EntityCoincidencia create(RequestCoincidenciaCreate request) {
		if (request.getObjetoPerdidoId().equals(request.getObjetoEncontradoId())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un objeto no puede coincidir consigo mismo");
		}
		if (repositoryCoincidencia.existsByObjetoPerdidoIdAndObjetoEncontradoId(request.getObjetoPerdidoId(),
				request.getObjetoEncontradoId())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una coincidencia para ese par de objetos");
		}

		EntityObjeto perdido = repositoryObjeto.findById(request.getObjetoPerdidoId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Objeto perdido no encontrado"));
		EntityObjeto encontrado = repositoryObjeto.findById(request.getObjetoEncontradoId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Objeto encontrado no encontrado"));

		if (perdido.getTipo() != EnumTipoObjeto.PERDIDO) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El objeto perdido debe tener tipo PERDIDO");
		}
		if (encontrado.getTipo() != EnumTipoObjeto.ENCONTRADO) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El objeto encontrado debe tener tipo ENCONTRADO");
		}

		EntityCoincidencia entity = new EntityCoincidencia();
		entity.setObjetoPerdidoId(request.getObjetoPerdidoId());
		entity.setObjetoEncontradoId(request.getObjetoEncontradoId());
		entity.setPuntaje(request.getPuntaje() == null ? new BigDecimal("0.00") : request.getPuntaje());
		entity.setEstado(EnumEstadoCoincidencia.SUGERIDA);
		entity.setFechaDeteccion(LocalDateTime.now());
		return repositoryCoincidencia.save(entity);
	}

	@Transactional
	public EntityCoincidencia update(Long id, RequestCoincidenciaUpdate request) {
		EntityCoincidencia entity = getById(id);
		validateTransition(entity.getEstado(), request.getEstado());
		if (request.getPuntaje() != null) {
			entity.setPuntaje(request.getPuntaje());
		}
		entity.setEstado(request.getEstado());
		if (request.getEstado() == EnumEstadoCoincidencia.CONFIRMADA
				|| request.getEstado() == EnumEstadoCoincidencia.RECHAZADA) {
			if (entity.getFechaResolucion() == null) {
				entity.setFechaResolucion(LocalDateTime.now());
			}
		}
		return repositoryCoincidencia.save(entity);
	}

	@Transactional
	public EntityCoincidencia updateEstado(Long id, RequestCoincidenciaEstadoPatch request) {
		EntityCoincidencia entity = getById(id);
		validateTransition(entity.getEstado(), request.getEstado());
		entity.setEstado(request.getEstado());
		if (request.getEstado() == EnumEstadoCoincidencia.CONFIRMADA
				|| request.getEstado() == EnumEstadoCoincidencia.RECHAZADA) {
			if (entity.getFechaResolucion() == null) {
				entity.setFechaResolucion(LocalDateTime.now());
			}
		}
		return repositoryCoincidencia.save(entity);
	}

	private void validateTransition(EnumEstadoCoincidencia current, EnumEstadoCoincidencia next) {
		if (current == next) {
			return;
		}
		if (current == EnumEstadoCoincidencia.SUGERIDA
				&& (next == EnumEstadoCoincidencia.CONFIRMADA || next == EnumEstadoCoincidencia.RECHAZADA)) {
			return;
		}
		throw new ResponseStatusException(HttpStatus.CONFLICT, "Transicion de estado no permitida");
	}

	@Transactional
	public void delete(Long id) {
		EntityCoincidencia entity = getById(id);
		repositoryCoincidencia.delete(entity);
	}
}
