package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityResponse;

import java.util.List;

public class CapacityResponseBuilder {

    private Long id = 1L;
    private String name = "Backend";
    private String description = "Backend development";
    private List<Long> technologyIds = List.of(1L, 2L, 3L);

    public static CapacityResponseBuilder aCapacityResponse() {
        return new CapacityResponseBuilder();
    }

    public CapacityResponseBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public CapacityResponseBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CapacityResponseBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public CapacityResponseBuilder withTechnologyIds(List<Long> technologyIds) {
        this.technologyIds = technologyIds;
        return this;
    }

    public CapacityResponse build() {
        return new CapacityResponse(id, name, description, technologyIds);
    }
}