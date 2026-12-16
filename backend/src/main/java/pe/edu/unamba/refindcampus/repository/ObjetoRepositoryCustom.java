package pe.edu.unamba.refindcampus.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

/**
 * Contrato para consultas dinamicas de objetos usando JPA Criteria API.
 */
public interface ObjetoRepositoryCustom {

	List<EntityObjeto> findAllByFilters(Long categoriaId, EnumTipoObjeto tipo, EnumEstadoObjeto estado);

	Page<EntityObjeto> findAllByFilters(Long categoriaId, EnumTipoObjeto tipo, EnumEstadoObjeto estado, Pageable pageable);

	Page<EntityObjeto> findAllByFilters(Long categoriaId, EnumTipoObjeto tipo, EnumEstadoObjeto estado,
			String texto, Pageable pageable);
}
