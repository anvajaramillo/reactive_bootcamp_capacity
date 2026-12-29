package com.reactive.bootcamp.capacity.domain.model.builder;

import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;

public class CapacityBootcampBuilder {

    private Long id = 1L;
    private Long capacityId = 1L;
    private Long bootcampId = 1L;
    private String capacityName;
    private String capacityDescription;

    public static CapacityBootcampBuilder aCapacityBootcamp() {
        return new CapacityBootcampBuilder();
    }

    public CapacityBootcampBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public CapacityBootcampBuilder withCapacityId(Long capacityId) {
        this.capacityId = capacityId;
        return this;
    }

    public CapacityBootcampBuilder withBootcampId(Long bootcampId) {
        this.bootcampId = bootcampId;
        return this;
    }

    public CapacityBootcampBuilder withCapacityName(String capacityName) {
        this.capacityName = capacityName;
        return this;
    }

    public CapacityBootcampBuilder withCapacityDescription(String capacityDescription) {
        this.capacityDescription = capacityDescription;
        return this;
    }

    public CapacityBootcamp build() {
        return new CapacityBootcamp(id, capacityId, bootcampId, capacityName, capacityDescription);
    }
}