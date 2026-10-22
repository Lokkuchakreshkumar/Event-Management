package com.klef.sdp.configuration;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class SwaggerConfig {

	@Bean
	public OpenAPI customOpenAPI() {
		SecurityScheme securityScheme = new SecurityScheme()
				.type(SecurityScheme.Type.HTTP)
				.scheme("bearer")
				.bearerFormat("JWT")
				.in(SecurityScheme.In.HEADER)
				.name("Authorization");

		SecurityRequirement securityRequirement = new SecurityRequirement()
				.addList("bearerAuth");

		Server directServer = new Server()
				.url("http://localhost:2007")
				.description("Direct Event Service URL");

		Server gatewayServer = new Server()
				.url("http://localhost:8000")
				.description("API Gateway URL");

		return new OpenAPI()
				.servers(List.of(directServer, gatewayServer))
				.components(new Components().addSecuritySchemes("bearerAuth", securityScheme))
				.security(List.of(securityRequirement))
				.info(new Info()
						.title("Event Service API")
						.version("1.0")
						.description("Event Management and Real-Time Seat Availability API Documentation")
						.contact(new Contact()
								.name("KL University")
								.email("event@example.com")));
	}
}