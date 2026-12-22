package pe.edu.unamba.refindcampus.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

	public static final String BEARER_AUTH = "bearerAuth";

	@Bean
	public OpenAPI refindCampusOpenAPI() {
		return new OpenAPI()
			.components(new Components().addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
				.type(SecurityScheme.Type.HTTP)
				.scheme("bearer")
				.bearerFormat("JWT")
				.description("Token de acceso emitido por Keycloak para ReFind Campus.")))
			.info(new Info()
				.title("ReFind Campus API")
				.description("API REST para gestion de objetos perdidos y encontrados - UNAMBA")
				.version("1.0.0"))
			.servers(List.of(new Server()
				.url("/")
				.description("Mismo origen del despliegue")));
	}
}
