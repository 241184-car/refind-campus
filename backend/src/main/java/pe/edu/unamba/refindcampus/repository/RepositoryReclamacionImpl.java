package pe.edu.unamba.refindcampus.repository;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import pe.edu.unamba.refindcampus.entity.EntityReclamacion;
import pe.edu.unamba.refindcampus.repository.criteria.ReclamacionFilterPredicateBuilder;
import pe.edu.unamba.refindcampus.repository.support.CriteriaQuerySupport;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoReclamacion;

@Repository
public class RepositoryReclamacionImpl implements ReclamacionRepositoryCustom {

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<EntityReclamacion> findAllByFilters(EnumEstadoReclamacion estado, Long usuarioId, Long objetoId) {
		return findAllByFilters(estado, usuarioId, objetoId, Pageable.unpaged()).getContent();
	}

	@Override
	public Page<EntityReclamacion> findAllByFilters(EnumEstadoReclamacion estado, Long usuarioId, Long objetoId,
			Pageable pageable) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<EntityReclamacion> query = cb.createQuery(EntityReclamacion.class);
		Root<EntityReclamacion> root = query.from(EntityReclamacion.class);
		query.where(ReclamacionFilterPredicateBuilder.build(cb, root, estado, usuarioId, objetoId)
				.toArray(Predicate[]::new));
		CriteriaQuerySupport.applySorting(cb, query, root, pageable);

		TypedQuery<EntityReclamacion> typedQuery = entityManager.createQuery(query);
		CriteriaQuerySupport.applyPagination(typedQuery, pageable);
		List<EntityReclamacion> content = typedQuery.getResultList();
		long total = pageable.isPaged()
				? CriteriaQuerySupport.countBy(entityManager, EntityReclamacion.class,
						countRoot -> ReclamacionFilterPredicateBuilder.build(cb, countRoot, estado, usuarioId, objetoId))
				: content.size();
		return CriteriaQuerySupport.toPage(content, pageable, total);
	}
}
