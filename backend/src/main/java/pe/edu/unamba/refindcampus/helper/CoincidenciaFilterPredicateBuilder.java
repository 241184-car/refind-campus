package pe.edu.unamba.refindcampus.helper;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import pe.edu.unamba.refindcampus.entity.EntityCoincidencia;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoCoincidencia;

public final class CoincidenciaFilterPredicateBuilder {
	private CoincidenciaFilterPredicateBuilder() {}

	public static List<Predicate> build(CriteriaBuilder cb, Root<EntityCoincidencia> root,
			EnumEstadoCoincidencia estado, Long objetoPerdidoId, Long objetoEncontradoId) {
		List<Predicate> predicates = new ArrayList<>();
		FilterPredicateSupport.addEqualIfPresent(cb, root, predicates, "estado", estado);
		FilterPredicateSupport.addEqualIfPresent(cb, root, predicates, "objetoPerdidoId", objetoPerdidoId);
		FilterPredicateSupport.addEqualIfPresent(cb, root, predicates, "objetoEncontradoId", objetoEncontradoId);
		return predicates;
	}
}
