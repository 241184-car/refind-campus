package pe.edu.unamba.refindcampus.repository.criteria;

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
		if (estado != null) predicates.add(cb.equal(root.get("estado"), estado));
		if (usuarioId != null) predicates.add(cb.equal(root.get("usuarioId"), usuarioId));
		if (objetoId != null) predicates.add(cb.equal(root.get("objetoId"), objetoId));
		return predicates;
	}
}
