package pe.edu.unamba.refindcampus.business;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.dto.request.RequestReclamacionCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestReclamacionResolver;
import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.entity.EntityReclamacion;
import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.repository.RepositoryObjeto;
import pe.edu.unamba.refindcampus.repository.RepositoryReclamacion;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoReclamacion;

@Service
public class BusinessReclamacion {

	private final RepositoryReclamacion repositoryReclamacion;
	private final RepositoryObjeto repositoryObjeto;
	private final RepositoryUsuario repositoryUsuario;
	private final BusinessUsuario businessUsuario;

	public BusinessReclamacion(RepositoryReclamacion repositoryReclamacion, RepositoryObjeto repositoryObjeto,
			RepositoryUsuario repositoryUsuario, BusinessUsuario businessUsuario) {
		this.repositoryReclamacion = repositoryReclamacion;
		this.repositoryObjeto = repositoryObjeto;
		this.repositoryUsuario = repositoryUsuario;
		this.businessUsuario = businessUsuario;
	}

	public List<EntityReclamacion> getAll(EnumEstadoReclamacion estado, Long usuarioId, Long objetoId, Jwt jwt) {
		Long usuarioVisible = businessUsuario.isAdmin(jwt) ? usuarioId : businessUsuario.getOrCreateFromJwt(jwt).getId();
		return repositoryReclamacion.findAllByFilters(estado, usuarioVisible, objetoId);
	}

	public List<EntityReclamacion> getByUsuario(Long usuarioId, Jwt jwt) {
		verificarAcceso(usuarioId, jwt);
		return repositoryReclamacion.findAllByFilters(null, usuarioId, null);
	}

	public List<EntityReclamacion> getByObjeto(Long objetoId) {
		return repositoryReclamacion.findAllByFilters(null, null, objetoId);
	}

	public EntityReclamacion getById(Long id, Jwt jwt) {
		EntityReclamacion entity = getById(id);
		verificarAcceso(entity.getUsuarioId(), jwt);
		return entity;
	}

	private void verificarAcceso(Long usuarioId, Jwt jwt) {
		if (!businessUsuario.isAdmin(jwt) && !usuarioId.equals(businessUsuario.getOrCreateFromJwt(jwt).getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puede consultar reclamaciones de otro usuario");
		}
	}

	private EntityReclamacion getById(Long id) {
		return repositoryReclamacion.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reclamacion no encontrada"));
	}

	@Transactional
	public EntityReclamacion create(RequestReclamacionCreate request, Jwt jwt) {
		Long usuarioId = businessUsuario.getOrCreateFromJwt(jwt).getId();
		if (!repositoryObjeto.existsById(request.getObjetoId())) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Objeto no encontrado");
		}
		if (!repositoryUsuario.existsById(usuarioId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
		}
		if (repositoryReclamacion.existsByObjetoIdAndUsuarioId(request.getObjetoId(), usuarioId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una reclamacion para ese objeto y usuario");
		}

		EntityObjeto objeto = repositoryObjeto.findById(request.getObjetoId()).orElseThrow();
		if (objeto.getEstado() == EnumEstadoObjeto.RECLAMADO || objeto.getEstado() == EnumEstadoObjeto.CERRADO) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "El objeto no puede ser reclamado");
		}

		EntityReclamacion entity = new EntityReclamacion();
		entity.setObjetoId(request.getObjetoId());
		entity.setUsuarioId(usuarioId);
		entity.setMensaje(request.getMensaje().trim());
		entity.setEstado(EnumEstadoReclamacion.PENDIENTE);
		entity.setFechaReclamacion(LocalDateTime.now());
		return repositoryReclamacion.save(entity);
	}

	@Transactional
	public EntityReclamacion resolver(Long id, RequestReclamacionResolver request) {
		EntityReclamacion entity = getById(id);
		if (entity.getEstado() != EnumEstadoReclamacion.PENDIENTE) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "La reclamacion ya fue resuelta");
		}
		if (request.getEstado() != EnumEstadoReclamacion.APROBADA
				&& request.getEstado() != EnumEstadoReclamacion.RECHAZADA) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de resolucion invalido");
		}

		entity.setEstado(request.getEstado());
		entity.setObservacionResolucion(request.getObservacionResolucion());
		entity.setFechaResolucion(LocalDateTime.now());

		if (request.getEstado() == EnumEstadoReclamacion.APROBADA) {
			EntityObjeto objeto = repositoryObjeto.findById(entity.getObjetoId()).orElseThrow();
			objeto.setEstado(EnumEstadoObjeto.RECLAMADO);
			objeto.setFechaActualizacion(LocalDateTime.now());
			repositoryObjeto.save(objeto);
		}

		return repositoryReclamacion.save(entity);
	}

	@Transactional
	public void delete(Long id) {
		EntityReclamacion entity = getById(id);
		if (entity.getEstado() != EnumEstadoReclamacion.PENDIENTE) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se pueden eliminar reclamaciones pendientes");
		}
		repositoryReclamacion.delete(entity);
	}
}
