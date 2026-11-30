package pe.edu.unamba.refindcampus.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import pe.edu.unamba.refindcampus.entity.EntityCoincidencia;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoCoincidencia;

public interface CoincidenciaRepositoryCustom {
	List<EntityCoincidencia> findAllByFilters(EnumEstadoCoincidencia estado, Long objetoPerdidoId, Long objetoEncontradoId);
	Page<EntityCoincidencia> findAllByFilters(EnumEstadoCoincidencia estado, Long objetoPerdidoId, Long objetoEncontradoId, Pageable pageable);
}
