package com.reactive.bootcamp.capacity.domain.model;

import java.util.List;

public record CapacityDetail(Long id, String name, String description, List<Technology> technologies) {

    public static CapacityDetail aCapacityDetail(CapacityBootcamp capacityBootcamp, List<Technology> technologies) {
        return new CapacityDetail(capacityBootcamp.capacityId(),
                capacityBootcamp.capacityName(),
                capacityBootcamp.capacityDescription(),
                technologies);
    }
}