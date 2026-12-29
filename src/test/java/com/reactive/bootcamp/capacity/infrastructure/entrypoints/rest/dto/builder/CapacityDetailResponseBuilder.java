package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityDetailResponse;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.TechnologyResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.TechnologyDetailResponse;

import java.util.List;

import static com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder.TechnologyDetailResponseBuilder.aTechnologyDetailResponse;

public class CapacityDetailResponseBuilder {

    private Long id = 1L;
    private String name = "Backend";
    private String description = "Backend development";
    private List<TechnologyDetailResponse> technologies = List.of(aTechnologyDetailResponse().build());

    public static CapacityDetailResponseBuilder aCapacityDetailResponse() {
        return new CapacityDetailResponseBuilder();
    }

    public CapacityDetailResponseBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public CapacityDetailResponseBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CapacityDetailResponseBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public CapacityDetailResponseBuilder withTechnologies(List<TechnologyDetailResponse> technologies) {
        this.technologies = technologies;
        return this;
    }

    public CapacityDetailResponse build() {
        return new CapacityDetailResponse(id, name, description, technologies);
    }
}