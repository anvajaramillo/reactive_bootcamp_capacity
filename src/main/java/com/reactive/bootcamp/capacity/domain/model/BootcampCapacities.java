package com.reactive.bootcamp.capacity.domain.model;

import java.util.List;

public record BootcampCapacities(Long bootcampId, List<CapacityDetail> capacities) {
}