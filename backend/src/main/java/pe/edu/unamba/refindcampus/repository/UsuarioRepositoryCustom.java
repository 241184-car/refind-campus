package pe.edu.unamba.refindcampus.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario;

public interface UsuarioRepositoryCustom {
	List<EntityUsuario> findAllByFilters(EnumRolUsuario rol, EnumEstadoUsuario estado);
	Page<EntityUsuario> findAllByFilters(EnumRolUsuario rol, EnumEstadoUsuario estado, Pageable pageable);
}
