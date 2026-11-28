package com.klef.sdp.configuration;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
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
				.url("http://localhost:2006")
				.description("Direct Booking Service URL");

		Server gatewayServer = new Server()
				.url("http://localhost:8000")
				.description("API Gateway URL");

		return new OpenAPI()
				.servers(List.of(directServer, gatewayServer))
				.components(new Components().addSecuritySchemes("bearerAuth", securityScheme))
				.security(List.of(securityRequirement))
				.info(new Info()
						.title("Booking Service API")
						.version("2.0.0")
						.description("Real-Time Ticket Booking, Seat Reservation, and Hold Lifecycle Management API Documentation")
						.contact(new Contact()
								.name("Dheeraj - KL University")
								.email("dheeraj@klu.in"))
						.license(new License()
								.name("Apache 2.0")
								.url("https://www.apache.org/licenses/LICENSE-2.0")));
	}
}
