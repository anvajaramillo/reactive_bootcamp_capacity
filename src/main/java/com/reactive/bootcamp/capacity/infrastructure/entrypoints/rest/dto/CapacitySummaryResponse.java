package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto;

import java.util.List;

public record CapacitySummaryResponse(Long id, String name, List<TechnologyDetailResponse> technologies) {
}