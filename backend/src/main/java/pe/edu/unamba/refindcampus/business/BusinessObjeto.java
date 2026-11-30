package pe.edu.unamba.refindcampus.business;

import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.event.ObjetoPerdidoCreadoEvent;

import pe.edu.unamba.refindcampus.dto.notification.ObjetoPerdidoNotificacion;
import pe.edu.unamba.refindcampus.dto.request.RequestObjetoCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestObjetoPatch;
import pe.edu.unamba.refindcampus.dto.request.RequestObjetoUpdate;
import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.repository.RepositoryCategoria;
import pe.edu.unamba.refindcampus.repository.RepositoryObjeto;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@Service
public class BusinessObjeto {

	private final RepositoryObjeto repositoryObjeto;
	private final RepositoryCategoria repositoryCategoria;
	private final RepositoryUsuario repositoryUsuario;
	private final ApplicationEventPublisher eventPublisher;

	public BusinessObjeto(RepositoryObjeto repositoryObjeto, RepositoryCategoria repositoryCategoria,
			RepositoryUsuario repositoryUsuario, ApplicationEventPublisher eventPublisher) {
		this.repositoryObjeto = repositoryObjeto;
		this.repositoryCategoria = repositoryCategoria;
		this.repositoryUsuario = repositoryUsuario;
		this.eventPublisher = eventPublisher;
	}

	public List<EntityObjeto> getAll(Long categoriaId, EnumTipoObjeto tipo, EnumEstadoObjeto estado) {
		return repositoryObjeto.findAllByFilters(categoriaId, tipo, estado);
	}

	public org.springframework.data.domain.Page<EntityObjeto> search(Long categoriaId, EnumTipoObjeto tipo,
			EnumEstadoObjeto estado, org.springframework.data.domain.Pageable pageable) {
		return repositoryObjeto.findAllByFilters(categoriaId, tipo, estado, pageable);
	}

	public EntityObjeto getById(Long id) {
		return repositoryObjeto.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Objeto no encontrado"));
	}

	private void validateCategoria(Long categoriaId) {
		if (!repositoryCategoria.existsById(categoriaId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria no encontrada");
		}
	}

	private void validateUsuario(Long usuarioId) {
		if (!repositoryUsuario.existsById(usuarioId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
		}
	}

	@Transactional
	public EntityObjeto create(RequestObjetoCreate request) {
		validateCategoria(request.getCategoriaId());
		validateUsuario(request.getUsuarioId());
		EntityObjeto entity = new EntityObjeto();
		entity.setTitulo(request.getTitulo().trim());
		entity.setDescripcion(request.getDescripcion().trim());
		entity.setTipo(request.getTipo());
		entity.setCategoriaId(request.getCategoriaId());
		entity.setUsuarioId(request.getUsuarioId());
		entity.setFechaEvento(request.getFechaEvento());
		entity.setLugar(request.getLugar().trim());
		entity.setEstado(request.getEstado() == null ? EnumEstadoObjeto.REGISTRADO : request.getEstado());
		entity.setImagenUrl(request.getImagenUrl());
		java.time.LocalDateTime now = java.time.LocalDateTime.now();
		entity.setFechaRegistro(now);
		entity.setFechaActualizacion(now);
		EntityObjeto saved = repositoryObjeto.save(entity);
		if (saved.getTipo() == EnumTipoObjeto.PERDIDO) {
			eventPublisher.publishEvent(new ObjetoPerdidoCreadoEvent(ObjetoPerdidoNotificacion.from(saved)));
		}
		return saved;
	}

	public EntityObjeto update(Long id, RequestObjetoUpdate request) {
		EntityObjeto entity = getById(id);
		validateCategoria(request.getCategoriaId());
		validateUsuario(request.getUsuarioId());
		entity.setTitulo(request.getTitulo().trim());
		entity.setDescripcion(request.getDescripcion().trim());
		entity.setTipo(request.getTipo());
		entity.setCategoriaId(request.getCategoriaId());
		entity.setUsuarioId(request.getUsuarioId());
		entity.setFechaEvento(request.getFechaEvento());
		entity.setLugar(request.getLugar().trim());
		entity.setEstado(request.getEstado());
		entity.setImagenUrl(request.getImagenUrl());
		entity.setFechaActualizacion(java.time.LocalDateTime.now());
		return repositoryObjeto.save(entity);
	}

	public EntityObjeto patch(Long id, RequestObjetoPatch request) {
		EntityObjeto entity = getById(id);
		if (request.getTitulo() != null) {
			entity.setTitulo(request.getTitulo().trim());
		}
		if (request.getDescripcion() != null) {
			entity.setDescripcion(request.getDescripcion().trim());
		}
		if (request.getTipo() != null) {
			entity.setTipo(request.getTipo());
		}
		if (request.getCategoriaId() != null) {
			validateCategoria(request.getCategoriaId());
			entity.setCategoriaId(request.getCategoriaId());
		}
		if (request.getUsuarioId() != null) {
			validateUsuario(request.getUsuarioId());
			entity.setUsuarioId(request.getUsuarioId());
		}
		if (request.getFechaEvento() != null) {
			entity.setFechaEvento(request.getFechaEvento());
		}
		if (request.getLugar() != null) {
			entity.setLugar(request.getLugar().trim());
		}
		if (request.getEstado() != null) {
			entity.setEstado(request.getEstado());
		}
		if (request.getImagenUrl() != null) {
			entity.setImagenUrl(request.getImagenUrl());
		}
		entity.setFechaActualizacion(java.time.LocalDateTime.now());
		return repositoryObjeto.save(entity);
	}

	public void delete(Long id) {
		EntityObjeto entity = getById(id);
		repositoryObjeto.delete(entity);
	}
}
