package pe.edu.unamba.refindcampus.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import pe.edu.unamba.refindcampus.entity.EntityReclamacion;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoReclamacion;

public interface ReclamacionRepositoryCustom {
	List<EntityReclamacion> findAllByFilters(EnumEstadoReclamacion estado, Long usuarioId, Long objetoId);
	Page<EntityReclamacion> findAllByFilters(EnumEstadoReclamacion estado, Long usuarioId, Long objetoId, Pageable pageable);
}
