package pe.edu.unamba.refindcampus.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI refindCampusOpenAPI() {
		return new OpenAPI()
			.info(new Info()
				.title("ReFind Campus API")
				.description("API REST para gestion de objetos perdidos y encontrados - UNAMBA")
				.version("1.0.0"));
	}
}
