package pe.edu.unamba.refindcampus.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import pe.edu.unamba.refindcampus.entity.EntityReclamacion;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoReclamacion;

@DataJpaTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.jpa.properties.hibernate.hbm2ddl.auto=create-drop"
})
class ReclamacionRepositoryIntegrationTest {

	@Autowired
	private RepositoryReclamacion repositoryReclamacion;

	@Test
	void findAllByFiltersAndUniqueConstraint() {
		EntityReclamacion reclamacion = new EntityReclamacion();
		reclamacion.setObjetoId(1L);
		reclamacion.setUsuarioId(1L);
		reclamacion.setMensaje("Mensaje");
		reclamacion.setEstado(EnumEstadoReclamacion.PENDIENTE);
		reclamacion.setFechaReclamacion(LocalDateTime.now());

		repositoryReclamacion.save(reclamacion);

		assertThat(repositoryReclamacion.findAllByFilters(EnumEstadoReclamacion.PENDIENTE, 1L, 1L)).hasSize(1);
		assertThat(repositoryReclamacion.existsByObjetoIdAndUsuarioId(1L, 1L)).isTrue();
	}

	@Test
	void findAllByFiltersPaginadoCuentaElTotalYOrdena() {
		for (int i = 1; i <= 3; i++) {
			EntityReclamacion reclamacion = new EntityReclamacion();
			reclamacion.setObjetoId((long) i);
			reclamacion.setUsuarioId(1L);
			reclamacion.setMensaje("Mensaje " + i);
			reclamacion.setEstado(EnumEstadoReclamacion.PENDIENTE);
			reclamacion.setFechaReclamacion(LocalDateTime.now().plusMinutes(i));
			repositoryReclamacion.save(reclamacion);
		}

		Page<EntityReclamacion> page = repositoryReclamacion.findAllByFilters(EnumEstadoReclamacion.PENDIENTE, 1L,
				null, PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "objetoId")));

		assertThat(page.getTotalElements()).isEqualTo(3);
		assertThat(page.getContent()).hasSize(2);
		assertThat(page.getContent().get(0).getObjetoId()).isEqualTo(3L);
	}
}
