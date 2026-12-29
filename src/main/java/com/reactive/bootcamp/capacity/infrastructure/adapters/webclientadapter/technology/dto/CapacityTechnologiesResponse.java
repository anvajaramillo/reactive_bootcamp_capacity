package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto;

import java.util.List;

public record CapacityTechnologiesResponse(Long capacityId, List<TechnologyResponse> technologies) {
}
