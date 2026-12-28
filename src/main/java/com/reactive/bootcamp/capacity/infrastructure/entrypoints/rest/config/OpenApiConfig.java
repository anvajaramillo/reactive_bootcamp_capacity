package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Capacity API",
        version = "1.0.0",
        description = "Manages the capacities that group the technologies of a bootcamp"))
public class OpenApiConfig {
}