package pe.edu.unamba.refindcampus.security;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import pe.edu.unamba.refindcampus.repository.RepositoryUsuario;
import pe.edu.unamba.refindcampus.staticdata.EnumEstadoUsuario;

@Component
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, JwtAuthenticationToken> {

	private final RepositoryUsuario repositoryUsuario;

	public KeycloakJwtAuthenticationConverter(RepositoryUsuario repositoryUsuario) {
		this.repositoryUsuario = repositoryUsuario;
	}

	@Override
	public JwtAuthenticationToken convert(Jwt jwt) {
		rechazarCuentaNoActiva(jwt);
		return new JwtAuthenticationToken(jwt, extractAuthorities(jwt));
	}

	/**
	 * Un token valido no basta: si el perfil local fue desactivado o bloqueado, la
	 * peticion se rechaza con 401 antes de llegar a cualquier controlador.
	 */
	private void rechazarCuentaNoActiva(Jwt jwt) {
		String subject = jwt.getSubject();
		if (subject == null || subject.isBlank()) {
			return;
		}
		repositoryUsuario.findByKeycloakId(subject)
				.filter(usuario -> usuario.getEstado() != null && usuario.getEstado() != EnumEstadoUsuario.ACTIVO)
				.ifPresent(usuario -> {
					throw new BadCredentialsException("La cuenta local esta inactiva o bloqueada");
				});
	}

	@SuppressWarnings("unchecked")
	private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
		Object realmAccessClaim = jwt.getClaim("realm_access");
		if (!(realmAccessClaim instanceof Map<?, ?> realmAccess)) {
			return Collections.emptyList();
		}
		Object rolesClaim = realmAccess.get("roles");
		if (!(rolesClaim instanceof List<?> roles)) {
			return Collections.emptyList();
		}
		return roles.stream()
				.filter(String.class::isInstance)
				.map(String.class::cast)
				.map(role -> new SimpleGrantedAuthority("ROLE_" + role))
				.map(GrantedAuthority.class::cast)
				.toList();
	}
}
