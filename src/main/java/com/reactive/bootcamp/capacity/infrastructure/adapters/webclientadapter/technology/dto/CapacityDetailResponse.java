package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto;

import java.util.List;

public record CapacityDetailResponse(Long id, String name, String description,
                                     List<TechnologyResponse> technologies) {
}
