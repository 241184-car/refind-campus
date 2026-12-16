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

import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.repository.criteria.ObjetoFilterPredicateBuilder;
import pe.edu.unamba.refindcampus.repository.support.CriteriaQuerySupport;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@Repository
public class RepositoryObjetoImpl implements ObjetoRepositoryCustom {

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<EntityObjeto> findAllByFilters(Long categoriaId, EnumTipoObjeto tipo, EnumEstadoObjeto estado) {
		return findAllByFilters(categoriaId, tipo, estado, org.springframework.data.domain.Pageable.unpaged())
			.getContent();
	}

	@Override
	public Page<EntityObjeto> findAllByFilters(Long categoriaId, EnumTipoObjeto tipo, EnumEstadoObjeto estado,
			Pageable pageable) {
		return findAllByFilters(categoriaId, tipo, estado, null, pageable);
	}

	@Override
	public Page<EntityObjeto> findAllByFilters(Long categoriaId, EnumTipoObjeto tipo, EnumEstadoObjeto estado,
			String texto, Pageable pageable) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();

		CriteriaQuery<EntityObjeto> contentQuery = cb.createQuery(EntityObjeto.class);
		Root<EntityObjeto> contentRoot = contentQuery.from(EntityObjeto.class);
		List<Predicate> predicates = ObjetoFilterPredicateBuilder.build(cb, contentRoot, categoriaId, tipo, estado,
				texto);
		contentQuery.where(cb.and(predicates.toArray(Predicate[]::new)));
		CriteriaQuerySupport.applySorting(cb, contentQuery, contentRoot, pageable);

		TypedQuery<EntityObjeto> typedQuery = entityManager.createQuery(contentQuery);
		CriteriaQuerySupport.applyPagination(typedQuery, pageable);
		List<EntityObjeto> content = typedQuery.getResultList();

		long total = pageable.isPaged()
				? CriteriaQuerySupport.countBy(entityManager, EntityObjeto.class,
						countRoot -> ObjetoFilterPredicateBuilder.build(cb, countRoot, categoriaId, tipo, estado, texto))
				: content.size();
		return CriteriaQuerySupport.toPage(content, pageable, total);
	}
}
