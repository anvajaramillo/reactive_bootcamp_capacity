package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto;

import java.util.List;

public record CapacityDetailResponse(Long id, String name, String description,
                                     List<TechnologyDetailResponse> technologies) {
}
