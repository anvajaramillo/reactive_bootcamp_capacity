package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampResponse;

public class CapacityBootcampResponseBuilder {

    private Long id = 1L;
    private Long capacityId = 1L;
    private Long bootcampId = 1L;

    public static CapacityBootcampResponseBuilder aCapacityBootcampResponse() {
        return new CapacityBootcampResponseBuilder();
    }

    public CapacityBootcampResponseBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public CapacityBootcampResponseBuilder withCapacityId(Long capacityId) {
        this.capacityId = capacityId;
        return this;
    }

    public CapacityBootcampResponseBuilder withBootcampId(Long bootcampId) {
        this.bootcampId = bootcampId;
        return this;
    }

    public CapacityBootcampResponse build() {
        return new CapacityBootcampResponse(id, capacityId, bootcampId);
    }
}