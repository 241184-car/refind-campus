package pe.edu.unamba.refindcampus.helper;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario;

public final class UsuarioFilterPredicateBuilder {
	private UsuarioFilterPredicateBuilder() {}

	public static List<Predicate> build(CriteriaBuilder cb, Root<EntityUsuario> root, EnumRolUsuario rol, EnumEstadoUsuario estado) {
		List<Predicate> predicates = new ArrayList<>();
		FilterPredicateSupport.addEqualIfPresent(cb, root, predicates, "rol", rol);
		FilterPredicateSupport.addEqualIfPresent(cb, root, predicates, "estado", estado);
		return predicates;
	}
}
