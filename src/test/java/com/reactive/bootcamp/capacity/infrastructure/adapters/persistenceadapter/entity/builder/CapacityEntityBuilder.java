package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.builder;

import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.CapacityEntity;

public class CapacityEntityBuilder {

    private Long id = 1L;
    private String name = "Backend";
    private String description = "Backend development";

    public static CapacityEntityBuilder aCapacityEntity() {
        return new CapacityEntityBuilder();
    }

    public CapacityEntityBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public CapacityEntityBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CapacityEntityBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public CapacityEntity build() {
        return new CapacityEntity(id, name, description);
    }
}