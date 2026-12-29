package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.TechnologyDetailResponse;

public class TechnologyDetailResponseBuilder {

    private Long id = 1L;
    private String name = "Java";

    public static TechnologyDetailResponseBuilder aTechnologyDetailResponse() {
        return new TechnologyDetailResponseBuilder();
    }

    public TechnologyDetailResponseBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public TechnologyDetailResponseBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public TechnologyDetailResponse build() {
        return new TechnologyDetailResponse(id, name);
    }
}