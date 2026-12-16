package pe.edu.unamba.refindcampus.security;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	@Profile("!test")
	public SecurityFilterChain securityFilterChain(HttpSecurity http, KeycloakJwtAuthenticationConverter converter,
			@Value("${refind.openapi.anonymous-access:false}") boolean anonymousOpenApi) throws Exception {
		http
			.cors(cors -> cors.configurationSource(corsConfigurationSource()))
			.csrf(csrf -> csrf.disable())
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(auth -> {
				if (anonymousOpenApi) {
					auth.requestMatchers(HttpMethod.GET, "/docs", "/swagger-ui/**",
							"/api-docs", "/api-docs.yaml", "/api-docs/swagger-config").permitAll();
				}
				auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/categorias/**", "/api/objetos/**").permitAll()
				.requestMatchers("/api/categorias/**").hasRole("ADMIN")
				.requestMatchers(HttpMethod.POST, "/api/objetos/**").authenticated()
				.requestMatchers(HttpMethod.PUT, "/api/objetos/**").authenticated()
				.requestMatchers(HttpMethod.PATCH, "/api/objetos/**").authenticated()
				.requestMatchers(HttpMethod.DELETE, "/api/objetos/**").authenticated()
				.requestMatchers(HttpMethod.GET, "/api/usuarios/me").authenticated()
				.requestMatchers(HttpMethod.HEAD, "/api/usuarios/me").authenticated()
				.requestMatchers("/api/usuarios/**").hasRole("ADMIN")
				.requestMatchers(HttpMethod.PUT, "/api/coincidencias/*").hasRole("ADMIN")
				.requestMatchers(HttpMethod.PATCH, "/api/coincidencias/*/estado").hasRole("ADMIN")
				.requestMatchers(HttpMethod.DELETE, "/api/coincidencias/*").hasRole("ADMIN")
				.requestMatchers("/api/coincidencias/**").authenticated()
				.requestMatchers(HttpMethod.PATCH, "/api/reclamaciones/*/resolver").hasRole("ADMIN")
				.requestMatchers("/api/reclamaciones/**").authenticated()
				.anyRequest().authenticated();
			})
			.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)));
		return http.build();
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOrigins(List.of("http://localhost:4200"));
		configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "Origin", "X-Requested-With"));
		configuration.setExposedHeaders(List.of("Authorization"));
		configuration.setAllowCredentials(true);
		configuration.setMaxAge(3600L);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

	@Bean
	@Profile("test")
	public SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
		http
			.csrf(csrf -> csrf.disable())
			.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
		return http.build();
	}
}
