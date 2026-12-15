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

import pe.edu.unamba.refindcampus.entity.EntityCoincidencia;
import pe.edu.unamba.refindcampus.repository.criteria.CoincidenciaFilterPredicateBuilder;
import pe.edu.unamba.refindcampus.repository.support.CriteriaQuerySupport;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoCoincidencia;

@Repository
public class RepositoryCoincidenciaImpl implements CoincidenciaRepositoryCustom {

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<EntityCoincidencia> findAllByFilters(EnumEstadoCoincidencia estado, Long objetoPerdidoId,
			Long objetoEncontradoId) {
		return findAllByFilters(estado, objetoPerdidoId, objetoEncontradoId, Pageable.unpaged()).getContent();
	}

	@Override
	public Page<EntityCoincidencia> findAllByFilters(EnumEstadoCoincidencia estado, Long objetoPerdidoId,
			Long objetoEncontradoId, Pageable pageable) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<EntityCoincidencia> query = cb.createQuery(EntityCoincidencia.class);
		Root<EntityCoincidencia> root = query.from(EntityCoincidencia.class);
		query.where(CoincidenciaFilterPredicateBuilder.build(cb, root, estado, objetoPerdidoId, objetoEncontradoId)
				.toArray(Predicate[]::new));
		CriteriaQuerySupport.applySorting(cb, query, root, pageable);

		TypedQuery<EntityCoincidencia> typedQuery = entityManager.createQuery(query);
		CriteriaQuerySupport.applyPagination(typedQuery, pageable);
		List<EntityCoincidencia> content = typedQuery.getResultList();
		long total = pageable.isPaged()
				? CriteriaQuerySupport.countBy(entityManager, EntityCoincidencia.class,
						countRoot -> CoincidenciaFilterPredicateBuilder.build(cb, countRoot, estado, objetoPerdidoId,
								objetoEncontradoId))
				: content.size();
		return CriteriaQuerySupport.toPage(content, pageable, total);
	}
}
