package com.reactive.bootcamp.capacity.domain.model.builder;

import com.reactive.bootcamp.capacity.domain.model.BootcampCapacities;
import com.reactive.bootcamp.capacity.domain.model.CapacityDetail;

import java.util.List;

import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityDetailBuilder.aCapacityDetail;

public class BootcampCapacitiesBuilder {

    private Long bootcampId = 1L;
    private List<CapacityDetail> capacities = List.of(aCapacityDetail().build());

    public static BootcampCapacitiesBuilder aBootcampCapacities() {
        return new BootcampCapacitiesBuilder();
    }

    public BootcampCapacitiesBuilder withBootcampId(Long bootcampId) {
        this.bootcampId = bootcampId;
        return this;
    }

    public BootcampCapacitiesBuilder withCapacities(List<CapacityDetail> capacities) {
        this.capacities = capacities;
        return this;
    }

    public BootcampCapacities build() {
        return new BootcampCapacities(bootcampId, capacities);
    }
}