package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityRequest;

import java.util.List;

public class CapacityRequestBuilder {

    private String name = "Backend";
    private String description = "Backend development";
    private List<Long> technologyIds = List.of(1L, 2L, 3L);

    public static CapacityRequestBuilder aCapacityRequest() {
        return new CapacityRequestBuilder();
    }

    public CapacityRequestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CapacityRequestBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public CapacityRequestBuilder withTechnologyIds(List<Long> technologyIds) {
        this.technologyIds = technologyIds;
        return this;
    }

    public CapacityRequest build() {
        return new CapacityRequest(name, description, technologyIds);
    }
}