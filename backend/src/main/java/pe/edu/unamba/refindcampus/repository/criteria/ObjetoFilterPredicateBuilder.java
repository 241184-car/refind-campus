package pe.edu.unamba.refindcampus.repository.criteria;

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

		if (categoriaId != null) {
			predicates.add(cb.equal(root.get("categoriaId"), categoriaId));
		}
		if (tipo != null) {
			predicates.add(cb.equal(root.get("tipo"), tipo));
		}
		if (estado != null) {
			predicates.add(cb.equal(root.get("estado"), estado));
		}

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
