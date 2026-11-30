package pe.edu.unamba.refindcampus.repository.criteria;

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
		if (rol != null) predicates.add(cb.equal(root.get("rol"), rol));
		if (estado != null) predicates.add(cb.equal(root.get("estado"), estado));
		return predicates;
	}
}
