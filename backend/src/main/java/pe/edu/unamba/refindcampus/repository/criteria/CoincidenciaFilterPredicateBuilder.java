package pe.edu.unamba.refindcampus.repository.criteria;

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
		if (estado != null) predicates.add(cb.equal(root.get("estado"), estado));
		if (objetoPerdidoId != null) predicates.add(cb.equal(root.get("objetoPerdidoId"), objetoPerdidoId));
		if (objetoEncontradoId != null) predicates.add(cb.equal(root.get("objetoEncontradoId"), objetoEncontradoId));
		return predicates;
	}
}
