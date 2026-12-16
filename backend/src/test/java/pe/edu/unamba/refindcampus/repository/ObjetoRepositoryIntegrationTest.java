package pe.edu.unamba.refindcampus.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import pe.edu.unamba.refindcampus.entity.EntityObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

@DataJpaTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.jpa.properties.hibernate.hbm2ddl.auto=create-drop",
		"spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class ObjetoRepositoryIntegrationTest {

	@Autowired
	private RepositoryObjeto repositoryObjeto;

	@Test
	void findAllByFiltersFiltersByCategoriaTipoAndEstado() {
		EntityObjeto first = new EntityObjeto();
		first.setTitulo("Objeto 1");
		first.setDescripcion("Descripcion 1");
		first.setTipo(EnumTipoObjeto.PERDIDO);
		first.setCategoriaId(1L);
		first.setUsuarioId(1L);
		first.setFechaEvento(LocalDateTime.now());
		first.setLugar("Lugar 1");
		first.setEstado(EnumEstadoObjeto.REGISTRADO);
		first.setFechaRegistro(LocalDateTime.now());
		first.setFechaActualizacion(LocalDateTime.now());

		EntityObjeto second = new EntityObjeto();
		second.setTitulo("Objeto 2");
		second.setDescripcion("Descripcion 2");
		second.setTipo(EnumTipoObjeto.ENCONTRADO);
		second.setCategoriaId(2L);
		second.setUsuarioId(2L);
		second.setFechaEvento(LocalDateTime.now());
		second.setLugar("Lugar 2");
		second.setEstado(EnumEstadoObjeto.CERRADO);
		second.setFechaRegistro(LocalDateTime.now());
		second.setFechaActualizacion(LocalDateTime.now());

		repositoryObjeto.save(first);
		repositoryObjeto.save(second);

		List<EntityObjeto> result = repositoryObjeto.findAllByFilters(1L, EnumTipoObjeto.PERDIDO,
				EnumEstadoObjeto.REGISTRADO);

		assertThat(result).hasSize(1);
		assertThat(result.get(0).getTitulo()).isEqualTo("Objeto 1");
	}

	@Test
	void findAllByFiltersWithPageableReturnsPageAndSorting() {
		for (int i = 1; i <= 3; i++) {
			EntityObjeto objeto = new EntityObjeto();
			objeto.setTitulo("Objeto " + i);
			objeto.setDescripcion("Descripcion " + i);
			objeto.setTipo(EnumTipoObjeto.PERDIDO);
			objeto.setCategoriaId(1L);
			objeto.setUsuarioId(1L);
			objeto.setFechaEvento(LocalDateTime.now());
			objeto.setLugar("Lugar " + i);
			objeto.setEstado(EnumEstadoObjeto.REGISTRADO);
			objeto.setFechaRegistro(LocalDateTime.now());
			objeto.setFechaActualizacion(LocalDateTime.now());
			repositoryObjeto.save(objeto);
		}

		Page<EntityObjeto> page = repositoryObjeto.findAllByFilters(1L, EnumTipoObjeto.PERDIDO,
				EnumEstadoObjeto.REGISTRADO, PageRequest.of(0, 2, Sort.by("titulo").ascending()));

		assertThat(page.getContent()).hasSize(2);
		assertThat(page.getTotalElements()).isEqualTo(3);
		assertThat(page.getContent().get(0).getTitulo()).isEqualTo("Objeto 1");
	}

	@Test
	void combinesTextAlternativesWithStructuredFiltersAndCountsMatches() {
		guardar("Mochila azul", "Cerca del aula", 1L);
		guardar("Bolso", "Junto a una MOCHILA", 1L);
		guardar("Mochila gris", "En la entrada", 2L);
		guardar("Cuaderno", "Sin identificar", 1L);

		var result = repositoryObjeto.findAllByFilters(1L, EnumTipoObjeto.PERDIDO,
				EnumEstadoObjeto.REGISTRADO, " mochila ", PageRequest.of(0, 1, Sort.by("titulo")));

		assertThat(result.getContent()).extracting(EntityObjeto::getTitulo).containsExactly("Bolso");
		assertThat(result.getTotalElements()).isEqualTo(2);
		assertThat(repositoryObjeto.findAllByFilters(null, null, null, "mochila",
				Pageable.unpaged()).getContent())
				.extracting(EntityObjeto::getTitulo).containsExactlyInAnyOrder("Mochila azul", "Bolso", "Mochila gris");
		assertThat(repositoryObjeto.findAllByFilters(null, null, null, "%_",
				Pageable.unpaged()).getContent()).isEmpty();
	}

	private void guardar(String titulo, String descripcion, Long categoriaId) {
		EntityObjeto objeto = new EntityObjeto();
		objeto.setTitulo(titulo);
		objeto.setDescripcion(descripcion);
		objeto.setTipo(EnumTipoObjeto.PERDIDO);
		objeto.setCategoriaId(categoriaId);
		objeto.setUsuarioId(1L);
		objeto.setFechaEvento(LocalDateTime.now());
		objeto.setLugar("Campus");
		objeto.setEstado(EnumEstadoObjeto.REGISTRADO);
		objeto.setFechaRegistro(LocalDateTime.now());
		objeto.setFechaActualizacion(LocalDateTime.now());
		repositoryObjeto.save(objeto);
	}
}
