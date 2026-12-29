package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampRequest;

public class CapacityBootcampRequestBuilder {

    private Long capacityId = 1L;
    private Long bootcampId = 1L;

    public static CapacityBootcampRequestBuilder aCapacityBootcampRequest() {
        return new CapacityBootcampRequestBuilder();
    }

    public CapacityBootcampRequestBuilder withCapacityId(Long capacityId) {
        this.capacityId = capacityId;
        return this;
    }

    public CapacityBootcampRequestBuilder withBootcampId(Long bootcampId) {
        this.bootcampId = bootcampId;
        return this;
    }

    public CapacityBootcampRequest build() {
        return new CapacityBootcampRequest(capacityId, bootcampId);
    }
}