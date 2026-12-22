package pe.edu.unamba.refindcampus.helper;

import java.util.List;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public final class FilterPredicateSupport {

	private FilterPredicateSupport() {
	}

	public static <T> void addEqualIfPresent(CriteriaBuilder criteriaBuilder, Root<?> root,
			List<Predicate> predicates, String attribute, T value) {
		if (value != null) {
			predicates.add(criteriaBuilder.equal(root.get(attribute), value));
		}
	}
}
