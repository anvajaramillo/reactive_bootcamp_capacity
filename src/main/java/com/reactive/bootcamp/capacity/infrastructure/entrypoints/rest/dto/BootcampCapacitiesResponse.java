package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto;

import java.util.List;

public record BootcampCapacitiesResponse(Long bootcampId, List<CapacitySummaryResponse> capacities) {
}