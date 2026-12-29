package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder;

import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.TechnologyCapacitiesRequest;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.TechnologyCapacityRequest;

import java.util.List;

import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder.TechnologyCapacityRequestBuilder.aTechnologyCapacityRequest;

public class TechnologyCapacitiesRequestBuilder {

    private List<TechnologyCapacityRequest> technologyCapacities = List.of(aTechnologyCapacityRequest().build());

    public static TechnologyCapacitiesRequestBuilder aTechnologyCapacitiesRequest() {
        return new TechnologyCapacitiesRequestBuilder();
    }

    public TechnologyCapacitiesRequestBuilder withTechnologyCapacities(
            List<TechnologyCapacityRequest> technologyCapacities) {
        this.technologyCapacities = technologyCapacities;
        return this;
    }

    public TechnologyCapacitiesRequest build() {
        return new TechnologyCapacitiesRequest(technologyCapacities);
    }
}