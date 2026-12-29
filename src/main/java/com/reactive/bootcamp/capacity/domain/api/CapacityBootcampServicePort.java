package com.reactive.bootcamp.capacity.domain.api;

import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import reactor.core.publisher.Flux;

import java.util.List;

public interface CapacityBootcampServicePort {
    Flux<CapacityBootcamp> registerCapacityBootcamps(List<CapacityBootcamp> capacityBootcamps);
}