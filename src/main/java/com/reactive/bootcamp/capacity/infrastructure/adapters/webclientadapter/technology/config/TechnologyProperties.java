package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties("technology-service")
public record TechnologyProperties(String baseUrl, @DefaultValue("5s") Duration timeout) {
}
