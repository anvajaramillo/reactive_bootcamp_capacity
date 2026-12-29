package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.BootcampCapacitiesResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacitySummaryResponse;

import java.util.List;

import static com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder.CapacitySummaryResponseBuilder.aCapacitySummaryResponse;

public class BootcampCapacitiesResponseBuilder {

    private Long bootcampId = 1L;
    private List<CapacitySummaryResponse> capacities = List.of(aCapacitySummaryResponse().build());

    public static BootcampCapacitiesResponseBuilder aBootcampCapacitiesResponse() {
        return new BootcampCapacitiesResponseBuilder();
    }

    public BootcampCapacitiesResponseBuilder withBootcampId(Long bootcampId) {
        this.bootcampId = bootcampId;
        return this;
    }

    public BootcampCapacitiesResponseBuilder withCapacities(List<CapacitySummaryResponse> capacities) {
        this.capacities = capacities;
        return this;
    }

    public BootcampCapacitiesResponse build() {
        return new BootcampCapacitiesResponse(bootcampId, capacities);
    }
}