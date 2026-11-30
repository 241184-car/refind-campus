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

import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.repository.criteria.ObjetoFilterPredicateBuilder;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@Repository
public class RepositoryObjetoImpl implements ObjetoRepositoryCustom {

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<EntityObjeto> findAllByFilters(Long categoriaId, EnumTipoObjeto tipo, EnumEstadoObjeto estado) {
		return findAllByFilters(categoriaId, tipo, estado, org.springframework.data.domain.Pageable.unpaged()).getContent();
	}

	@Override
	public Page<EntityObjeto> findAllByFilters(Long categoriaId, EnumTipoObjeto tipo, EnumEstadoObjeto estado,
			Pageable pageable) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();

		CriteriaQuery<EntityObjeto> contentQuery = cb.createQuery(EntityObjeto.class);
		Root<EntityObjeto> contentRoot = contentQuery.from(EntityObjeto.class);
		List<Predicate> predicates = ObjetoFilterPredicateBuilder.build(cb, contentRoot, categoriaId, tipo, estado);
		contentQuery.where(predicates.toArray(new Predicate[0]));
		applySorting(cb, contentQuery, contentRoot, pageable);

		TypedQuery<EntityObjeto> typedQuery = entityManager.createQuery(contentQuery);
		if (pageable.isPaged()) {
			typedQuery.setFirstResult((int) pageable.getOffset());
			typedQuery.setMaxResults(pageable.getPageSize());
		}
		List<EntityObjeto> content = typedQuery.getResultList();

		long total = countByFilters(cb, categoriaId, tipo, estado);

		if (pageable.isUnpaged()) {
			return new PageImpl<>(content);
		}
		return new PageImpl<>(content, pageable, total);
	}

	private void applySorting(CriteriaBuilder cb, CriteriaQuery<EntityObjeto> query, Root<EntityObjeto> root,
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

	private long countByFilters(CriteriaBuilder cb, Long categoriaId, EnumTipoObjeto tipo, EnumEstadoObjeto estado) {
		CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
		Root<EntityObjeto> countRoot = countQuery.from(EntityObjeto.class);
		List<Predicate> predicates = ObjetoFilterPredicateBuilder.build(cb, countRoot, categoriaId, tipo, estado);
		countQuery.select(cb.count(countRoot));
		countQuery.where(predicates.toArray(new Predicate[0]));
		return entityManager.createQuery(countQuery).getSingleResult();
	}
}
