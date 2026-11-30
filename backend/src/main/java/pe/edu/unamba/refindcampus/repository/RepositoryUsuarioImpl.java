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

import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.repository.criteria.UsuarioFilterPredicateBuilder;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario;

@Repository
public class RepositoryUsuarioImpl implements UsuarioRepositoryCustom {

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<EntityUsuario> findAllByFilters(EnumRolUsuario rol, EnumEstadoUsuario estado) {
		return findAllByFilters(rol, estado, org.springframework.data.domain.Pageable.unpaged()).getContent();
	}

	@Override
	public Page<EntityUsuario> findAllByFilters(EnumRolUsuario rol, EnumEstadoUsuario estado, Pageable pageable) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<EntityUsuario> query = cb.createQuery(EntityUsuario.class);
		Root<EntityUsuario> root = query.from(EntityUsuario.class);
		List<Predicate> predicates = UsuarioFilterPredicateBuilder.build(cb, root, rol, estado);
		query.where(predicates.toArray(new Predicate[0]));
		applySorting(cb, query, root, pageable);

		TypedQuery<EntityUsuario> typedQuery = entityManager.createQuery(query);
		if (pageable.isPaged()) {
			typedQuery.setFirstResult((int) pageable.getOffset());
			typedQuery.setMaxResults(pageable.getPageSize());
		}
		List<EntityUsuario> content = typedQuery.getResultList();
		long total = countByFilters(cb, rol, estado);

		if (pageable.isUnpaged()) {
			return new PageImpl<>(content);
		}
		return new PageImpl<>(content, pageable, total);
	}

	private void applySorting(CriteriaBuilder cb, CriteriaQuery<EntityUsuario> query, Root<EntityUsuario> root,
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

	private long countByFilters(CriteriaBuilder cb, EnumRolUsuario rol, EnumEstadoUsuario estado) {
		CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
		Root<EntityUsuario> countRoot = countQuery.from(EntityUsuario.class);
		List<Predicate> predicates = UsuarioFilterPredicateBuilder.build(cb, countRoot, rol, estado);
		countQuery.select(cb.count(countRoot));
		countQuery.where(predicates.toArray(new Predicate[0]));
		return entityManager.createQuery(countQuery).getSingleResult();
	}
}
