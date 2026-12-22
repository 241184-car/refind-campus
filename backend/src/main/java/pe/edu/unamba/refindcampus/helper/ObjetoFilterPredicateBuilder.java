package pe.edu.unamba.refindcampus.helper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

/**
 * Construye dinamicamente los predicados de filtrado para EntityObjeto.
 * Esta clase permite probar la logica de filtros sin depender de la base de datos.
 */
public final class ObjetoFilterPredicateBuilder {

	private ObjetoFilterPredicateBuilder() {
	}

	public static List<Predicate> build(CriteriaBuilder cb, Root<EntityObjeto> root, Long categoriaId,
			EnumTipoObjeto tipo, EnumEstadoObjeto estado) {
		return build(cb, root, categoriaId, tipo, estado, null);
	}

	public static List<Predicate> build(CriteriaBuilder cb, Root<EntityObjeto> root, Long categoriaId,
			EnumTipoObjeto tipo, EnumEstadoObjeto estado, String texto) {
		List<Predicate> predicates = new ArrayList<>();

		FilterPredicateSupport.addEqualIfPresent(cb, root, predicates, "categoriaId", categoriaId);
		FilterPredicateSupport.addEqualIfPresent(cb, root, predicates, "tipo", tipo);
		FilterPredicateSupport.addEqualIfPresent(cb, root, predicates, "estado", estado);

		if (texto != null && !texto.isBlank()) {
			String patron = "%" + texto.strip().toLowerCase(Locale.ROOT)
					.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
			predicates.add(cb.or(
					cb.like(cb.lower(root.<String>get("titulo")), patron, '!'),
					cb.like(cb.lower(root.<String>get("descripcion")), patron, '!')));
		}
		return predicates;
	}
}
