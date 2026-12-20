package pe.edu.unamba.refindcampus.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unamba.refindcampus.dto.request.RequestUsuarioCreate;
import pe.edu.unamba.refindcampus.dto.request.RequestUsuarioEstadoPatch;
import pe.edu.unamba.refindcampus.dto.request.RequestUsuarioPerfilUpdate;
import pe.edu.unamba.refindcampus.entity.EntityUsuario;
import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumRolUsuario;

@ExtendWith(MockitoExtension.class)
class BusinessUsuarioGestionTest {

	@Mock
	private RepositoryUsuario repositoryUsuario;

	@InjectMocks
	private BusinessUsuario businessUsuario;

	@Test
	void getAllDelegatesFilters() {
		EntityUsuario entity = usuario(1L, "kc-1");
		when(repositoryUsuario.findAllByFilters(EnumRolUsuario.ADMIN, EnumEstadoUsuario.ACTIVO))
				.thenReturn(List.of(entity));

		List<EntityUsuario> result = businessUsuario.getAll(EnumRolUsuario.ADMIN, EnumEstadoUsuario.ACTIVO);

		assertEquals(List.of(entity), result);
	}

	@Test
	void getByIdReturnsUserWhenExists() {
		EntityUsuario entity = usuario(1L, "kc-1");
		when(repositoryUsuario.findById(1L)).thenReturn(Optional.of(entity));

		assertSame(entity, businessUsuario.getById(1L));
	}

	@Test
	void getByIdThrowsNotFoundWhenMissing() {
		when(repositoryUsuario.findById(99L)).thenReturn(Optional.empty());

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessUsuario.getById(99L));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void getByKeycloakIdReturnsUserWhenExists() {
		EntityUsuario entity = usuario(1L, "kc-1");
		when(repositoryUsuario.findByKeycloakId("kc-1")).thenReturn(Optional.of(entity));

		assertSame(entity, businessUsuario.getByKeycloakId("kc-1"));
	}

	@Test
	void getByKeycloakIdThrowsNotFoundWhenMissing() {
		when(repositoryUsuario.findByKeycloakId("kc-x")).thenReturn(Optional.empty());

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessUsuario.getByKeycloakId("kc-x"));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void createWithDuplicatedKeycloakIdThrowsConflict() {
		when(repositoryUsuario.existsByKeycloakId("kc-1")).thenReturn(true);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessUsuario.create(requestCreate("kc-1", "ana@test.com")));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
		verify(repositoryUsuario, never()).save(any());
	}

	@Test
	void createWithDuplicatedEmailThrowsConflict() {
		when(repositoryUsuario.existsByKeycloakId("kc-2")).thenReturn(false);
		when(repositoryUsuario.existsByEmail("ana@test.com")).thenReturn(true);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessUsuario.create(requestCreate("kc-2", "ana@test.com")));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
		verify(repositoryUsuario, never()).save(any());
	}

	@Test
	void createTrimsFieldsAndAssignsStudentRole() {
		RequestUsuarioCreate request = new RequestUsuarioCreate();
		request.setKeycloakId("  kc-2  ");
		request.setNombre("  Ana  ");
		request.setApellido("  Quispe  ");
		request.setEmail("  ana@test.com  ");
		request.setTelefono("987654321");
		when(repositoryUsuario.existsByKeycloakId("  kc-2  ")).thenReturn(false);
		when(repositoryUsuario.existsByEmail("  ana@test.com  ")).thenReturn(false);
		when(repositoryUsuario.save(any(EntityUsuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

		EntityUsuario result = businessUsuario.create(request);

		assertEquals("kc-2", result.getKeycloakId());
		assertEquals("Ana", result.getNombre());
		assertEquals("Quispe", result.getApellido());
		assertEquals("ana@test.com", result.getEmail());
		assertEquals("987654321", result.getTelefono());
		assertEquals(EnumRolUsuario.ESTUDIANTE, result.getRol());
		assertEquals(EnumEstadoUsuario.ACTIVO, result.getEstado());
		assertNotNull(result.getFechaRegistro());
		assertNotNull(result.getFechaActualizacion());
	}

	@Test
	void updateProfileAllowsOwnerAndKeepsSameEmail() {
		EntityUsuario entity = usuario(1L, "kc-owner");
		entity.setEmail("owner@test.com");
		when(repositoryUsuario.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryUsuario.save(any(EntityUsuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
		RequestUsuarioPerfilUpdate request = perfilUpdate("  Ana  ", "  Quispe  ", "owner@test.com", "999");

		EntityUsuario result = businessUsuario.updateProfile(1L, request, jwt("kc-owner", false));

		assertEquals("Ana", result.getNombre());
		assertEquals("Quispe", result.getApellido());
		assertEquals("owner@test.com", result.getEmail());
		assertEquals("999", result.getTelefono());
		verify(repositoryUsuario, never()).existsByEmail(any());
	}

	@Test
	void updateProfileAllowsAdminToEditAnotherUser() {
		EntityUsuario entity = usuario(7L, "kc-other");
		entity.setEmail("other@test.com");
		when(repositoryUsuario.findById(7L)).thenReturn(Optional.of(entity));
		when(repositoryUsuario.existsByEmail("new@test.com")).thenReturn(false);
		when(repositoryUsuario.save(any(EntityUsuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
		RequestUsuarioPerfilUpdate request = perfilUpdate("Otro", "Usuario", "new@test.com", null);

		EntityUsuario result = businessUsuario.updateProfile(7L, request, jwt("admin-sub", true));

		assertEquals("new@test.com", result.getEmail());
		assertNull(result.getTelefono());
	}

	@Test
	void updateProfileRejectsDifferentUserForNonAdmin() {
		EntityUsuario entity = usuario(7L, "kc-other");
		when(repositoryUsuario.findById(7L)).thenReturn(Optional.of(entity));
		RequestUsuarioPerfilUpdate request = perfilUpdate("Otro", "Usuario", "other@test.com", null);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessUsuario.updateProfile(7L, request, jwt("kc-owner", false)));
		assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
		verify(repositoryUsuario, never()).save(any());
	}

	@Test
	void updateProfileWithDuplicatedEmailThrowsConflict() {
		EntityUsuario entity = usuario(1L, "kc-owner");
		entity.setEmail("owner@test.com");
		when(repositoryUsuario.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryUsuario.existsByEmail("used@test.com")).thenReturn(true);
		RequestUsuarioPerfilUpdate request = perfilUpdate("Ana", "Quispe", "used@test.com", null);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessUsuario.updateProfile(1L, request, jwt("kc-owner", false)));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
		verify(repositoryUsuario, never()).save(any());
	}

	@Test
	void updateProfileMissingUserThrowsNotFound() {
		when(repositoryUsuario.findById(99L)).thenReturn(Optional.empty());
		RequestUsuarioPerfilUpdate request = perfilUpdate("Ana", "Quispe", "ana@test.com", null);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessUsuario.updateProfile(99L, request, jwt("kc-owner", false)));
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
	}

	@Test
	void updateEstadoSavesNewState() {
		EntityUsuario entity = usuario(1L, "kc-1");
		when(repositoryUsuario.findById(1L)).thenReturn(Optional.of(entity));
		when(repositoryUsuario.save(any(EntityUsuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
		RequestUsuarioEstadoPatch request = new RequestUsuarioEstadoPatch();
		request.setEstado(EnumEstadoUsuario.INACTIVO);

		EntityUsuario result = businessUsuario.updateEstado(1L, request);

		assertEquals(EnumEstadoUsuario.INACTIVO, result.getEstado());
		assertNotNull(result.getFechaActualizacion());
	}

	@Test
	void getOrCreateFromJwtSynchronizesLocalRoleWithKeycloak() {
		EntityUsuario entity = usuario(1L, "kc-1");
		entity.setRol(EnumRolUsuario.ADMIN);
		entity.setEstado(EnumEstadoUsuario.ACTIVO);
		when(repositoryUsuario.findByKeycloakId("kc-1")).thenReturn(Optional.of(entity));
		when(repositoryUsuario.save(any(EntityUsuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

		EntityUsuario result = businessUsuario.getOrCreateFromJwt(jwt("kc-1", false));

		assertEquals(EnumRolUsuario.ESTUDIANTE, result.getRol());
		assertNotNull(result.getFechaActualizacion());
		verify(repositoryUsuario).save(entity);
	}

	@Test
	void getOrCreateFromJwtKeepsRoleWhenItMatchesKeycloak() {
		EntityUsuario entity = usuario(1L, "kc-1");
		entity.setRol(EnumRolUsuario.ADMIN);
		entity.setEstado(EnumEstadoUsuario.ACTIVO);
		when(repositoryUsuario.findByKeycloakId("kc-1")).thenReturn(Optional.of(entity));

		EntityUsuario result = businessUsuario.getOrCreateFromJwt(jwt("kc-1", true));

		assertEquals(EnumRolUsuario.ADMIN, result.getRol());
		verify(repositoryUsuario, never()).save(any());
	}

	@Test
	void getOrCreateFromJwtRejectsMissingSubject() {
		Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").claim("scope", "test").build();

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessUsuario.getOrCreateFromJwt(jwt));
		assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
	}

	@Test
	void getOrCreateFromJwtRejectsBlankSubject() {
		Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject("   ").build();

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessUsuario.getOrCreateFromJwt(jwt));
		assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
	}

	@Test
	void getOrCreateFromJwtCreatesProfileWithTokenClaims() {
		when(repositoryUsuario.findByKeycloakId("kc-new")).thenReturn(Optional.empty());
		when(repositoryUsuario.saveAndFlush(any(EntityUsuario.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "none")
				.subject("kc-new")
				.claim("given_name", "Ana")
				.claim("family_name", "Quispe")
				.claim("email", "ana@test.com")
				.claim("telefono", " 987654321 ")
				.claim("realm_access", Map.of("roles", List.of("ADMIN")))
				.build();

		EntityUsuario result = businessUsuario.getOrCreateFromJwt(jwt);

		assertEquals("kc-new", result.getKeycloakId());
		assertEquals("Ana", result.getNombre());
		assertEquals("Quispe", result.getApellido());
		assertEquals("ana@test.com", result.getEmail());
		assertEquals("987654321", result.getTelefono());
		assertEquals(EnumRolUsuario.ADMIN, result.getRol());
		assertEquals(EnumEstadoUsuario.ACTIVO, result.getEstado());
		assertNotNull(result.getFechaRegistro());
	}

	@Test
	void getOrCreateFromJwtUsesDefaultsAndPhoneNumberFallback() {
		when(repositoryUsuario.findByKeycloakId("kc-default")).thenReturn(Optional.empty());
		when(repositoryUsuario.saveAndFlush(any(EntityUsuario.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "none")
				.subject("kc-default")
				.claim("preferred_username", "ana")
				.claim("phone_number", "+51999888777")
				.build();

		EntityUsuario result = businessUsuario.getOrCreateFromJwt(jwt);

		assertEquals("ana", result.getNombre());
		assertEquals("Keycloak", result.getApellido());
		assertEquals("kc-default@keycloak.local", result.getEmail());
		assertEquals("+51999888777", result.getTelefono());
		assertEquals(EnumRolUsuario.ESTUDIANTE, result.getRol());
	}

	@Test
	void getOrCreateFromJwtIgnoresBlankPhoneClaims() {
		when(repositoryUsuario.findByKeycloakId("kc-sin-telefono")).thenReturn(Optional.empty());
		when(repositoryUsuario.saveAndFlush(any(EntityUsuario.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "none")
				.subject("kc-sin-telefono")
				.claim("telefono", "   ")
				.claim("phone_number", "   ")
				.build();

		EntityUsuario result = businessUsuario.getOrCreateFromJwt(jwt);

		assertNull(result.getTelefono());
	}

	@Test
	void getOrCreateFromJwtConvertsNonStringPhoneClaim() {
		when(repositoryUsuario.findByKeycloakId("kc-numerico")).thenReturn(Optional.empty());
		when(repositoryUsuario.saveAndFlush(any(EntityUsuario.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "none")
				.subject("kc-numerico")
				.claim("telefono", 987654321L)
				.build();

		EntityUsuario result = businessUsuario.getOrCreateFromJwt(jwt);

		assertEquals("987654321", result.getTelefono());
	}

	@Test
	void getOrCreateFromJwtDefaultsRoleWhenRealmAccessIsNotAMap() {
		when(repositoryUsuario.findByKeycloakId("kc-rol")).thenReturn(Optional.empty());
		when(repositoryUsuario.saveAndFlush(any(EntityUsuario.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "none")
				.subject("kc-rol")
				.claim("realm_access", "sin roles")
				.build();

		EntityUsuario result = businessUsuario.getOrCreateFromJwt(jwt);

		assertEquals(EnumRolUsuario.ESTUDIANTE, result.getRol());
	}

	@Test
	void getOrCreateFromJwtDefaultsRoleWhenRolesClaimIsNotAList() {
		when(repositoryUsuario.findByKeycloakId("kc-rol-2")).thenReturn(Optional.empty());
		when(repositoryUsuario.saveAndFlush(any(EntityUsuario.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "none")
				.subject("kc-rol-2")
				.claim("realm_access", Map.of("roles", "ADMIN"))
				.build();

		EntityUsuario result = businessUsuario.getOrCreateFromJwt(jwt);

		assertEquals(EnumRolUsuario.ESTUDIANTE, result.getRol());
	}

	@Test
	void getOrCreateFromJwtRecoversProfileInsertedConcurrently() {
		EntityUsuario existing = usuario(5L, "kc-race");
		existing.setRol(EnumRolUsuario.ESTUDIANTE);
		when(repositoryUsuario.findByKeycloakId("kc-race"))
				.thenReturn(Optional.empty(), Optional.of(existing));
		when(repositoryUsuario.saveAndFlush(any(EntityUsuario.class)))
				.thenThrow(new DataIntegrityViolationException("duplicado"));
		Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject("kc-race").build();

		assertSame(existing, businessUsuario.getOrCreateFromJwt(jwt));
	}

	@Test
	void getOrCreateFromJwtRethrowsWhenConcurrentProfileCannotBeFound() {
		DataIntegrityViolationException failure = new DataIntegrityViolationException("duplicado");
		when(repositoryUsuario.findByKeycloakId("kc-race"))
				.thenReturn(Optional.empty(), Optional.empty());
		when(repositoryUsuario.saveAndFlush(any(EntityUsuario.class))).thenThrow(failure);
		Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject("kc-race").build();

		DataIntegrityViolationException ex = assertThrows(DataIntegrityViolationException.class,
				() -> businessUsuario.getOrCreateFromJwt(jwt));
		assertSame(failure, ex);
	}

	@Test
	void isAdminRecognizesRealmAdminRole() {
		assertTrue(businessUsuario.isAdmin(jwt("kc-1", true)));
	}

	@Test
	void isAdminReturnsFalseWithoutAdminRole() {
		assertFalse(businessUsuario.isAdmin(jwt("kc-1", false)));
	}

	@Test
	void isAdminReturnsFalseWhenRealmAccessIsNotAMap() {
		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "none")
				.subject("kc-1")
				.claim("realm_access", "texto")
				.build();

		assertFalse(businessUsuario.isAdmin(jwt));
	}

	@Test
	void isAdminReturnsFalseWhenRolesClaimIsNotAList() {
		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "none")
				.subject("kc-1")
				.claim("realm_access", Map.of("roles", "ADMIN"))
				.build();

		assertFalse(businessUsuario.isAdmin(jwt));
	}

	@Test
	void deleteRemovesExistingUser() {
		EntityUsuario entity = usuario(1L, "kc-1");
		when(repositoryUsuario.findById(1L)).thenReturn(Optional.of(entity));

		businessUsuario.delete(1L);

		verify(repositoryUsuario).delete(entity);
	}

	@Test
	void deleteWithAssociatedRecordsThrowsConflict() {
		EntityUsuario entity = usuario(1L, "kc-1");
		when(repositoryUsuario.findById(1L)).thenReturn(Optional.of(entity));
		doThrow(new RuntimeException("fk")).when(repositoryUsuario).delete(entity);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> businessUsuario.delete(1L));
		assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
	}

	private RequestUsuarioCreate requestCreate(String keycloakId, String email) {
		RequestUsuarioCreate request = new RequestUsuarioCreate();
		request.setKeycloakId(keycloakId);
		request.setNombre("Ana");
		request.setApellido("Quispe");
		request.setEmail(email);
		return request;
	}

	private RequestUsuarioPerfilUpdate perfilUpdate(String nombre, String apellido, String email, String telefono) {
		RequestUsuarioPerfilUpdate request = new RequestUsuarioPerfilUpdate();
		request.setNombre(nombre);
		request.setApellido(apellido);
		request.setEmail(email);
		request.setTelefono(telefono);
		return request;
	}

	private EntityUsuario usuario(Long id, String keycloakId) {
		EntityUsuario entity = new EntityUsuario();
		entity.setId(id);
		entity.setKeycloakId(keycloakId);
		entity.setEmail("user@test.com");
		return entity;
	}

	private Jwt jwt(String subject, boolean admin) {
		Jwt.Builder builder = Jwt.withTokenValue("token")
				.header("alg", "none")
				.subject(subject);
		if (admin) {
			builder.claim("realm_access", Map.of("roles", List.of("ADMIN")));
		}
		return builder.build();
	}
}
