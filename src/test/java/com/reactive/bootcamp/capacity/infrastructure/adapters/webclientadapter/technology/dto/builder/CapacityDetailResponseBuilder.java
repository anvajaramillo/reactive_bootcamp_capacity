package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder;

import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.CapacityDetailResponse;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.TechnologyResponse;

import java.util.List;

import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder.TechnologyResponseBuilder.aTechnologyResponse;

public class CapacityDetailResponseBuilder {

    private Long id = 1L;
    private String name = "Backend";
    private String description = "Backend development";
    private List<TechnologyResponse> technologies = List.of(aTechnologyResponse().build());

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

    public CapacityDetailResponseBuilder withTechnologies(List<TechnologyResponse> technologies) {
        this.technologies = technologies;
        return this;
    }

    public CapacityDetailResponse build() {
        return new CapacityDetailResponse(id, name, description, technologies);
    }
}