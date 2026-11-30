package pe.edu.unamba.refindcampus.security;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, JwtAuthenticationToken> {

	@Override
	public JwtAuthenticationToken convert(Jwt jwt) {
		return new JwtAuthenticationToken(jwt, extractAuthorities(jwt));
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
