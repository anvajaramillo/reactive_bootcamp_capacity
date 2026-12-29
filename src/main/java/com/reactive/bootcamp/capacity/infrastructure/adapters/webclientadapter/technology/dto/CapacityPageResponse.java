package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto;

import java.util.List;

public record CapacityPageResponse(List<CapacityDetailResponse> content, int page, int size, long totalElements) {
}
