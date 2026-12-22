package pe.edu.unamba.refindcampus.helper;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import pe.edu.unamba.refindcampus.entity.EntityReclamacion;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoReclamacion;

public final class ReclamacionFilterPredicateBuilder {
	private ReclamacionFilterPredicateBuilder() {}

	public static List<Predicate> build(CriteriaBuilder cb, Root<EntityReclamacion> root,
			EnumEstadoReclamacion estado, Long usuarioId, Long objetoId) {
		List<Predicate> predicates = new ArrayList<>();
		FilterPredicateSupport.addEqualIfPresent(cb, root, predicates, "estado", estado);
		FilterPredicateSupport.addEqualIfPresent(cb, root, predicates, "usuarioId", usuarioId);
		FilterPredicateSupport.addEqualIfPresent(cb, root, predicates, "objetoId", objetoId);
		return predicates;
	}
}
