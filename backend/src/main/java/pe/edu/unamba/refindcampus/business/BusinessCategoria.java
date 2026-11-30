package pe.edu.unamba.refindcampus.business;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.dto.request.RequestCategoriaCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestCategoriaPatch;
import pe.edu.unamba.refindcampus.dto.request.RequestCategoriaUpdate;
import pe.edu.unamba.refindcampus.entity.EntityCategoria;
import pe.edu.unamba.refindcampus.repository.RepositoryCategoria;
import pe.edu.unamba.refindcampus.repository.RepositoryObjeto;

@Service
public class BusinessCategoria {

	private final RepositoryCategoria repositoryCategoria;
	private final RepositoryObjeto repositoryObjeto;

	public BusinessCategoria(RepositoryCategoria repositoryCategoria, RepositoryObjeto repositoryObjeto) {
		this.repositoryCategoria = repositoryCategoria;
		this.repositoryObjeto = repositoryObjeto;
	}

	public List<EntityCategoria> getAll() {
		return repositoryCategoria.findAll();
	}

	public EntityCategoria getById(Long id) {
		return repositoryCategoria.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria no encontrada"));
	}

	public EntityCategoria create(RequestCategoriaCreate request) {
		if (repositoryCategoria.existsByNombre(request.getNombre())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una categoria con ese nombre");
		}
		EntityCategoria entity = new EntityCategoria();
		entity.setNombre(request.getNombre().trim());
		entity.setDescripcion(request.getDescripcion());
		entity.setActivo(request.getActivo() == null ? Boolean.TRUE : request.getActivo());
		entity.setFechaCreacion(java.time.LocalDateTime.now());
		return repositoryCategoria.save(entity);
	}

	public EntityCategoria update(Long id, RequestCategoriaUpdate request) {
		EntityCategoria entity = getById(id);
		if (!entity.getNombre().equals(request.getNombre())
				&& repositoryCategoria.existsByNombre(request.getNombre())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una categoria con ese nombre");
		}
		entity.setNombre(request.getNombre().trim());
		entity.setDescripcion(request.getDescripcion());
		entity.setActivo(request.getActivo());
		return repositoryCategoria.save(entity);
	}

	public EntityCategoria patch(Long id, RequestCategoriaPatch request) {
		EntityCategoria entity = getById(id);
		if (request.getNombre() != null) {
			if (!entity.getNombre().equals(request.getNombre())
					&& repositoryCategoria.existsByNombre(request.getNombre())) {
				throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una categoria con ese nombre");
			}
			entity.setNombre(request.getNombre().trim());
		}
		if (request.getDescripcion() != null) {
			entity.setDescripcion(request.getDescripcion());
		}
		if (request.getActivo() != null) {
			entity.setActivo(request.getActivo());
		}
		return repositoryCategoria.save(entity);
	}

	public void delete(Long id) {
		EntityCategoria entity = getById(id);
		if (repositoryObjeto.countByCategoriaId(id) > 0) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar una categoria con objetos asociados");
		}
		repositoryCategoria.delete(entity);
	}
}
