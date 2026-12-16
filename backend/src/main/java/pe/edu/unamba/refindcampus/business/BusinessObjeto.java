package pe.edu.unamba.refindcampus.business;

import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.event.ObjetoPerdidoCreadoEvent;

import pe.edu.unamba.refindcampus.dto.notification.ObjetoPerdidoNotificacion;
import pe.edu.unamba.refindcampus.dto.request.RequestObjetoCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestObjetoPatch;
import pe.edu.unamba.refindcampus.dto.request.RequestObjetoUpdate;
import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.repository.RepositoryCategoria;
import pe.edu.unamba.refindcampus.repository.RepositoryCoincidencia;
import pe.edu.unamba.refindcampus.repository.RepositoryObjeto;
import pe.edu.unamba.refindcampus.repository.RepositoryReclamacion;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@Service
public class BusinessObjeto {

	private final RepositoryObjeto repositoryObjeto;
	private final RepositoryCategoria repositoryCategoria;
	private final RepositoryUsuario repositoryUsuario;
	private final RepositoryCoincidencia repositoryCoincidencia;
	private final RepositoryReclamacion repositoryReclamacion;
	private final BusinessUsuario businessUsuario;
	private final ApplicationEventPublisher eventPublisher;
	private final TransactionTemplate transactions;

	public BusinessObjeto(RepositoryObjeto repositoryObjeto, RepositoryCategoria repositoryCategoria,
			RepositoryUsuario repositoryUsuario, RepositoryCoincidencia repositoryCoincidencia,
			RepositoryReclamacion repositoryReclamacion, BusinessUsuario businessUsuario,
			ApplicationEventPublisher eventPublisher, TransactionTemplate transactions) {
		this.repositoryObjeto = repositoryObjeto;
		this.repositoryCategoria = repositoryCategoria;
		this.repositoryUsuario = repositoryUsuario;
		this.repositoryCoincidencia = repositoryCoincidencia;
		this.repositoryReclamacion = repositoryReclamacion;
		this.businessUsuario = businessUsuario;
		this.eventPublisher = eventPublisher;
		this.transactions = transactions;
	}

	public List<EntityObjeto> getAll(Long categoriaId, EnumTipoObjeto tipo, EnumEstadoObjeto estado, String texto) {
		return repositoryObjeto.findAllByFilters(categoriaId, tipo, estado, texto,
				org.springframework.data.domain.Pageable.unpaged()).getContent();
	}

	public org.springframework.data.domain.Page<EntityObjeto> search(Long categoriaId, EnumTipoObjeto tipo,
			EnumEstadoObjeto estado, String texto, org.springframework.data.domain.Pageable pageable) {
		return repositoryObjeto.findAllByFilters(categoriaId, tipo, estado, texto, pageable);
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

	private Jwt requireIdentity(JwtAuthenticationToken authentication) {
		if (authentication == null || !authentication.isAuthenticated()
				|| authentication.getToken().getSubject() == null || authentication.getToken().getSubject().isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identidad no disponible");
		}
		return authentication.getToken();
	}

	private boolean isAdmin(JwtAuthenticationToken authentication) {
		return authentication.getAuthorities().stream()
				.anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
	}

	private EntityObjeto getEditableObject(Long id, JwtAuthenticationToken authentication) {
		Jwt jwt = requireIdentity(authentication);
		EntityObjeto entity = repositoryObjeto.findByIdForUpdate(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Objeto no encontrado"));
		if (!isAdmin(authentication) && repositoryUsuario.findByKeycloakId(jwt.getSubject())
				.map(EntityUsuario::getId).filter(entity.getUsuarioId()::equals).isEmpty()) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puede modificar un objeto ajeno");
		}
		return entity;
	}

	private boolean hasHistory(Long id) {
		return repositoryCoincidencia.existsByObjetoPerdidoIdOrObjetoEncontradoId(id, id)
				|| repositoryReclamacion.existsByObjetoId(id);
	}

	private void validateChanges(EntityObjeto entity, EnumTipoObjeto tipo, EnumEstadoObjeto estado,
			JwtAuthenticationToken authentication) {
		if (tipo != null && tipo != entity.getTipo() && hasHistory(entity.getId())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede cambiar el tipo de un objeto con historial");
		}
		if (estado == null || estado == entity.getEstado()) {
			return;
		}
		if (!isAdmin(authentication)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo un administrador puede cambiar el estado");
		}
		if (estado == EnumEstadoObjeto.CERRADO) {
			return;
		}
		boolean revision = entity.getEstado() == EnumEstadoObjeto.REGISTRADO && estado == EnumEstadoObjeto.EN_REVISION;
		boolean registro = entity.getEstado() == EnumEstadoObjeto.EN_REVISION && estado == EnumEstadoObjeto.REGISTRADO;
		if (!revision && !registro) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Transicion de estado reservada a su flujo de negocio");
		}
	}

	public EntityObjeto create(RequestObjetoCreate request, JwtAuthenticationToken authentication) {
		Jwt jwt = requireIdentity(authentication);
		validateCategoria(request.getCategoriaId());
		if (request.getEstado() != null && request.getEstado() != EnumEstadoObjeto.REGISTRADO) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un objeto nuevo debe estar registrado");
		}
		Long propietarioId = businessUsuario.getOrCreateFromJwt(jwt).getId();
		EntityObjeto entity = new EntityObjeto();
		entity.setTitulo(request.getTitulo().trim());
		entity.setDescripcion(request.getDescripcion().trim());
		entity.setTipo(request.getTipo());
		entity.setCategoriaId(request.getCategoriaId());
		entity.setUsuarioId(propietarioId);
		entity.setFechaEvento(request.getFechaEvento());
		entity.setLugar(request.getLugar().trim());
		entity.setEstado(EnumEstadoObjeto.REGISTRADO);
		entity.setImagenUrl(request.getImagenUrl());
		java.time.LocalDateTime now = java.time.LocalDateTime.now();
		entity.setFechaRegistro(now);
		entity.setFechaActualizacion(now);
		return transactions.execute(status -> {
			EntityObjeto saved = repositoryObjeto.save(entity);
			if (saved.getTipo() == EnumTipoObjeto.PERDIDO) {
				eventPublisher.publishEvent(new ObjetoPerdidoCreadoEvent(ObjetoPerdidoNotificacion.from(saved)));
			}
			return saved;
		});
	}

	@Transactional(isolation = Isolation.READ_COMMITTED)
	public EntityObjeto update(Long id, RequestObjetoUpdate request, JwtAuthenticationToken authentication) {
		EntityObjeto entity = getEditableObject(id, authentication);
		validateChanges(entity, request.getTipo(), request.getEstado(), authentication);
		validateCategoria(request.getCategoriaId());
		entity.setTitulo(request.getTitulo().trim());
		entity.setDescripcion(request.getDescripcion().trim());
		entity.setTipo(request.getTipo());
		entity.setCategoriaId(request.getCategoriaId());
		entity.setFechaEvento(request.getFechaEvento());
		entity.setLugar(request.getLugar().trim());
		if (request.getEstado() != null) {
			entity.setEstado(request.getEstado());
		}
		entity.setImagenUrl(request.getImagenUrl());
		entity.setFechaActualizacion(java.time.LocalDateTime.now());
		return repositoryObjeto.save(entity);
	}

	@Transactional(isolation = Isolation.READ_COMMITTED)
	public EntityObjeto patch(Long id, RequestObjetoPatch request, JwtAuthenticationToken authentication) {
		EntityObjeto entity = getEditableObject(id, authentication);
		validateChanges(entity, request.getTipo(), request.getEstado(), authentication);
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

	@Transactional(isolation = Isolation.READ_COMMITTED)
	public void delete(Long id, JwtAuthenticationToken authentication) {
		EntityObjeto entity = getEditableObject(id, authentication);
		// La fila padre bloqueada impide que una FK concurrente se consolide entre la comprobación y el borrado.
		if (hasHistory(id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar un objeto con historial");
		}
		repositoryObjeto.delete(entity);
	}
}
