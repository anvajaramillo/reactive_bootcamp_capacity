package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampsRequest;

import java.util.List;

import static com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder.CapacityBootcampRequestBuilder.aCapacityBootcampRequest;

public class CapacityBootcampsRequestBuilder {

    private List<CapacityBootcampRequest> capacityBootcamps = List.of(aCapacityBootcampRequest().build());

    public static CapacityBootcampsRequestBuilder aCapacityBootcampsRequest() {
        return new CapacityBootcampsRequestBuilder();
    }

    public CapacityBootcampsRequestBuilder withCapacityBootcamps(List<CapacityBootcampRequest> capacityBootcamps) {
        this.capacityBootcamps = capacityBootcamps;
        return this;
    }

    public CapacityBootcampsRequest build() {
        return new CapacityBootcampsRequest(capacityBootcamps);
    }
}