package pe.edu.unamba.refindcampus.repository;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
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
import org.springframework.stereotype.Repository;

import pe.edu.unamba.refindcampus.entity.EntityCoincidencia;
import pe.edu.unamba.refindcampus.repository.criteria.CoincidenciaFilterPredicateBuilder;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoCoincidencia;

@Repository
public class RepositoryCoincidenciaImpl implements CoincidenciaRepositoryCustom {

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<EntityCoincidencia> findAllByFilters(EnumEstadoCoincidencia estado, Long objetoPerdidoId,
			Long objetoEncontradoId) {
		return findAllByFilters(estado, objetoPerdidoId, objetoEncontradoId,
				org.springframework.data.domain.Pageable.unpaged()).getContent();
	}

	@Override
	public Page<EntityCoincidencia> findAllByFilters(EnumEstadoCoincidencia estado, Long objetoPerdidoId,
			Long objetoEncontradoId, Pageable pageable) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<EntityCoincidencia> query = cb.createQuery(EntityCoincidencia.class);
		Root<EntityCoincidencia> root = query.from(EntityCoincidencia.class);
		List<Predicate> predicates = CoincidenciaFilterPredicateBuilder.build(cb, root, estado, objetoPerdidoId,
				objetoEncontradoId);
		query.where(predicates.toArray(new Predicate[0]));
		applySorting(cb, query, root, pageable);

		TypedQuery<EntityCoincidencia> typedQuery = entityManager.createQuery(query);
		if (pageable.isPaged()) {
			typedQuery.setFirstResult((int) pageable.getOffset());
			typedQuery.setMaxResults(pageable.getPageSize());
		}
		List<EntityCoincidencia> content = typedQuery.getResultList();
		long total = countByFilters(cb, estado, objetoPerdidoId, objetoEncontradoId);

		if (pageable.isUnpaged()) {
			return new PageImpl<>(content);
		}
		return new PageImpl<>(content, pageable, total);
	}

	private void applySorting(CriteriaBuilder cb, CriteriaQuery<EntityCoincidencia> query, Root<EntityCoincidencia> root,
			Pageable pageable) {
		if (pageable == null || pageable.getSort().isUnsorted()) {
			return;
		}
		List<Order> orders = new ArrayList<>();
		for (Sort.Order sortOrder : pageable.getSort()) {
			if (sortOrder.isAscending()) {
				orders.add(cb.asc(root.get(sortOrder.getProperty())));
			} else {
				orders.add(cb.desc(root.get(sortOrder.getProperty())));
			}
		}
		if (!orders.isEmpty()) {
			query.orderBy(orders);
		}
	}

	private long countByFilters(CriteriaBuilder cb, EnumEstadoCoincidencia estado, Long objetoPerdidoId,
			Long objetoEncontradoId) {
		CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
		Root<EntityCoincidencia> countRoot = countQuery.from(EntityCoincidencia.class);
		List<Predicate> predicates = CoincidenciaFilterPredicateBuilder.build(cb, countRoot, estado, objetoPerdidoId,
				objetoEncontradoId);
		countQuery.select(cb.count(countRoot));
		countQuery.where(predicates.toArray(new Predicate[0]));
		return entityManager.createQuery(countQuery).getSingleResult();
	}
}
