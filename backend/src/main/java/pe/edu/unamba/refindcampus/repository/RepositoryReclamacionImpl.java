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

import pe.edu.unamba.refindcampus.entity.EntityReclamacion;
import pe.edu.unamba.refindcampus.repository.criteria.ReclamacionFilterPredicateBuilder;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoReclamacion;

@Repository
public class RepositoryReclamacionImpl implements ReclamacionRepositoryCustom {

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<EntityReclamacion> findAllByFilters(EnumEstadoReclamacion estado, Long usuarioId, Long objetoId) {
		return findAllByFilters(estado, usuarioId, objetoId, org.springframework.data.domain.Pageable.unpaged()).getContent();
	}

	@Override
	public Page<EntityReclamacion> findAllByFilters(EnumEstadoReclamacion estado, Long usuarioId, Long objetoId,
			Pageable pageable) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<EntityReclamacion> query = cb.createQuery(EntityReclamacion.class);
		Root<EntityReclamacion> root = query.from(EntityReclamacion.class);
		List<Predicate> predicates = ReclamacionFilterPredicateBuilder.build(cb, root, estado, usuarioId, objetoId);
		query.where(predicates.toArray(new Predicate[0]));
		applySorting(cb, query, root, pageable);

		TypedQuery<EntityReclamacion> typedQuery = entityManager.createQuery(query);
		if (pageable.isPaged()) {
			typedQuery.setFirstResult((int) pageable.getOffset());
			typedQuery.setMaxResults(pageable.getPageSize());
		}
		List<EntityReclamacion> content = typedQuery.getResultList();
		long total = countByFilters(cb, estado, usuarioId, objetoId);

		if (pageable.isUnpaged()) {
			return new PageImpl<>(content);
		}
		return new PageImpl<>(content, pageable, total);
	}

	private void applySorting(CriteriaBuilder cb, CriteriaQuery<EntityReclamacion> query, Root<EntityReclamacion> root,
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

	private long countByFilters(CriteriaBuilder cb, EnumEstadoReclamacion estado, Long usuarioId, Long objetoId) {
		CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
		Root<EntityReclamacion> countRoot = countQuery.from(EntityReclamacion.class);
		List<Predicate> predicates = ReclamacionFilterPredicateBuilder.build(cb, countRoot, estado, usuarioId, objetoId);
		countQuery.select(cb.count(countRoot));
		countQuery.where(predicates.toArray(new Predicate[0]));
		return entityManager.createQuery(countQuery).getSingleResult();
	}
}
