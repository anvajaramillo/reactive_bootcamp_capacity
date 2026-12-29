package com.reactive.bootcamp.capacity.domain.model;

import java.util.List;

public record CapacityDetail(Long id, String name, String description, List<Technology> technologies) {
}
