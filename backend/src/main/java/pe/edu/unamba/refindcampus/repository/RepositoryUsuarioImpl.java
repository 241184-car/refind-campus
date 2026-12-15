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

import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.repository.criteria.UsuarioFilterPredicateBuilder;
import pe.edu.unamba.refindcampus.repository.support.CriteriaQuerySupport;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario;

@Repository
public class RepositoryUsuarioImpl implements UsuarioRepositoryCustom {

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<EntityUsuario> findAllByFilters(EnumRolUsuario rol, EnumEstadoUsuario estado) {
		return findAllByFilters(rol, estado, Pageable.unpaged()).getContent();
	}

	@Override
	public Page<EntityUsuario> findAllByFilters(EnumRolUsuario rol, EnumEstadoUsuario estado, Pageable pageable) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<EntityUsuario> query = cb.createQuery(EntityUsuario.class);
		Root<EntityUsuario> root = query.from(EntityUsuario.class);
		query.where(UsuarioFilterPredicateBuilder.build(cb, root, rol, estado).toArray(Predicate[]::new));
		CriteriaQuerySupport.applySorting(cb, query, root, pageable);

		TypedQuery<EntityUsuario> typedQuery = entityManager.createQuery(query);
		CriteriaQuerySupport.applyPagination(typedQuery, pageable);
		List<EntityUsuario> content = typedQuery.getResultList();
		long total = pageable.isPaged()
				? CriteriaQuerySupport.countBy(entityManager, EntityUsuario.class,
						countRoot -> UsuarioFilterPredicateBuilder.build(cb, countRoot, rol, estado))
				: content.size();
		return CriteriaQuerySupport.toPage(content, pageable, total);
	}
}
