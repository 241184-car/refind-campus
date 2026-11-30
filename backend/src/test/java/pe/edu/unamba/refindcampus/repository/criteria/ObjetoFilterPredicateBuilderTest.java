package pe.edu.unamba.refindcampus.repository.criteria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.junit.jupiter.api.Test;

import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

class ObjetoFilterPredicateBuilderTest {

	@Test
	void buildsPredicateForEachProvidedFilter() {
		CriteriaBuilder cb = mock(CriteriaBuilder.class);
		Root<EntityObjeto> root = mock(Root.class);
		Path<Object> categoriaPath = mock(Path.class);
		Path<Object> tipoPath = mock(Path.class);
		Path<Object> estadoPath = mock(Path.class);
		Predicate categoriaPredicate = mock(Predicate.class);
		Predicate tipoPredicate = mock(Predicate.class);
		Predicate estadoPredicate = mock(Predicate.class);

		when(root.get("categoriaId")).thenReturn(categoriaPath);
		when(root.get("tipo")).thenReturn(tipoPath);
		when(root.get("estado")).thenReturn(estadoPath);
		when(cb.equal(categoriaPath, 1L)).thenReturn(categoriaPredicate);
		when(cb.equal(tipoPath, EnumTipoObjeto.PERDIDO)).thenReturn(tipoPredicate);
		when(cb.equal(estadoPath, EnumEstadoObjeto.REGISTRADO)).thenReturn(estadoPredicate);

		var predicates = ObjetoFilterPredicateBuilder.build(cb, root, 1L, EnumTipoObjeto.PERDIDO,
				EnumEstadoObjeto.REGISTRADO);

		assertEquals(3, predicates.size());
		verify(cb).equal(categoriaPath, 1L);
		verify(cb).equal(tipoPath, EnumTipoObjeto.PERDIDO);
		verify(cb).equal(estadoPath, EnumEstadoObjeto.REGISTRADO);
	}

	@Test
	void buildsNoPredicatesWhenAllFiltersAreNull() {
		CriteriaBuilder cb = mock(CriteriaBuilder.class);
		Root<EntityObjeto> root = mock(Root.class);

		var predicates = ObjetoFilterPredicateBuilder.build(cb, root, null, null, null);

		assertEquals(0, predicates.size());
	}
}
