package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto;

import java.util.List;

public record CapacityResponse(Long id, String name, String description, List<Long> technologyIds) {
}