package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.builder;

import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.CapacityBootcampEntity;

public class CapacityBootcampEntityBuilder {

    private Long id = 1L;
    private Long capacityId = 1L;
    private Long bootcampId = 1L;
    private String capacityName;
    private String capacityDescription;

    public static CapacityBootcampEntityBuilder aCapacityBootcampEntity() {
        return new CapacityBootcampEntityBuilder();
    }

    public CapacityBootcampEntityBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public CapacityBootcampEntityBuilder withCapacityId(Long capacityId) {
        this.capacityId = capacityId;
        return this;
    }

    public CapacityBootcampEntityBuilder withBootcampId(Long bootcampId) {
        this.bootcampId = bootcampId;
        return this;
    }

    public CapacityBootcampEntityBuilder withCapacityName(String capacityName) {
        this.capacityName = capacityName;
        return this;
    }

    public CapacityBootcampEntityBuilder withCapacityDescription(String capacityDescription) {
        this.capacityDescription = capacityDescription;
        return this;
    }

    public CapacityBootcampEntity build() {
        return new CapacityBootcampEntity(id, capacityId, bootcampId, capacityName, capacityDescription);
    }
}