package com.reactive.bootcamp.capacity.domain.model.builder;

import com.reactive.bootcamp.capacity.domain.model.CapacityDetail;
import com.reactive.bootcamp.capacity.domain.model.Technology;

import java.util.List;

import static com.reactive.bootcamp.capacity.domain.model.builder.TechnologyBuilder.aTechnology;

public class CapacityDetailBuilder {

    private Long id = 1L;
    private String name = "Backend";
    private String description = "Backend development";
    private List<Technology> technologies = List.of(aTechnology().build());

    public static CapacityDetailBuilder aCapacityDetail() {
        return new CapacityDetailBuilder();
    }

    public CapacityDetailBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public CapacityDetailBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CapacityDetailBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public CapacityDetailBuilder withTechnologies(List<Technology> technologies) {
        this.technologies = technologies;
        return this;
    }

    public CapacityDetail build() {
        return new CapacityDetail(id, name, description, technologies);
    }
}