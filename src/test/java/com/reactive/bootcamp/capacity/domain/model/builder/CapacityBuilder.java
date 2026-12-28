package com.reactive.bootcamp.capacity.domain.model.builder;

import com.reactive.bootcamp.capacity.domain.model.Capacity;

import java.util.List;

public class CapacityBuilder {

    private Long id = 1L;
    private String name = "Backend";
    private String description = "Backend development";
    private List<Long> technologyIds = List.of(1L, 2L, 3L);

    public static CapacityBuilder aCapacity() {
        return new CapacityBuilder();
    }

    public CapacityBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public CapacityBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CapacityBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public CapacityBuilder withTechnologyIds(List<Long> technologyIds) {
        this.technologyIds = technologyIds;
        return this;
    }

    public Capacity build() {
        return new Capacity(id, name, description, technologyIds);
    }
}