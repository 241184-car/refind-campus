package pe.edu.unamba.refindcampus.repository.support;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Utilidades compartidas por los repositorios personalizados que construyen
 * consultas Criteria: ordenamiento dinamico, paginacion y conteo de resultados.
 */
public final class CriteriaQuerySupport {

	private CriteriaQuerySupport() {
	}

	public static void applySorting(CriteriaBuilder criteriaBuilder, CriteriaQuery<?> query, Root<?> root,
			Pageable pageable) {
		if (pageable == null || pageable.getSort().isUnsorted()) {
			return;
		}
		List<Order> orders = new ArrayList<>();
		for (Sort.Order sortOrder : pageable.getSort()) {
			if (sortOrder.isAscending()) {
				orders.add(criteriaBuilder.asc(root.get(sortOrder.getProperty())));
			} else {
				orders.add(criteriaBuilder.desc(root.get(sortOrder.getProperty())));
			}
		}
		if (!orders.isEmpty()) {
			query.orderBy(orders);
		}
	}

	public static void applyPagination(TypedQuery<?> typedQuery, Pageable pageable) {
		if (pageable != null && pageable.isPaged()) {
			typedQuery.setFirstResult((int) pageable.getOffset());
			typedQuery.setMaxResults(pageable.getPageSize());
		}
	}

	public static <T> long countBy(EntityManager entityManager, Class<T> type,
			Function<Root<T>, List<Predicate>> predicateFactory) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
		CriteriaQuery<Long> countQuery = criteriaBuilder.createQuery(Long.class);
		Root<T> countRoot = countQuery.from(type);
		countQuery.select(criteriaBuilder.count(countRoot));
		countQuery.where(predicateFactory.apply(countRoot).toArray(Predicate[]::new));
		return entityManager.createQuery(countQuery).getSingleResult();
	}

	public static <T> Page<T> toPage(List<T> content, Pageable pageable, long total) {
		if (pageable == null || pageable.isUnpaged()) {
			return new PageImpl<>(content);
		}
		return new PageImpl<>(content, pageable, total);
	}
}
