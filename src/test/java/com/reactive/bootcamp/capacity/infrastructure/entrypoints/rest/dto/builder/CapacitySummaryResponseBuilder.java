package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacitySummaryResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.TechnologyDetailResponse;

import java.util.List;

import static com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder.TechnologyDetailResponseBuilder.aTechnologyDetailResponse;

public class CapacitySummaryResponseBuilder {

    private Long id = 1L;
    private String name = "Backend";
    private List<TechnologyDetailResponse> technologies = List.of(aTechnologyDetailResponse().build());

    public static CapacitySummaryResponseBuilder aCapacitySummaryResponse() {
        return new CapacitySummaryResponseBuilder();
    }

    public CapacitySummaryResponseBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public CapacitySummaryResponseBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CapacitySummaryResponseBuilder withTechnologies(List<TechnologyDetailResponse> technologies) {
        this.technologies = technologies;
        return this;
    }

    public CapacitySummaryResponse build() {
        return new CapacitySummaryResponse(id, name, technologies);
    }
}