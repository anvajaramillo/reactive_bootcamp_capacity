package com.reactive.bootcamp.capacity.domain.api;

import com.reactive.bootcamp.capacity.domain.model.BootcampCapacities;
import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;

public interface CapacityBootcampServicePort {
    Flux<CapacityBootcamp> registerCapacityBootcamps(List<CapacityBootcamp> capacityBootcamps);
    Flux<BootcampCapacities> findCapacitiesByBootcampIds(Set<Long> bootcampIds);
    Mono<Void> deleteCapacitiesByBootcampId(Long bootcampId);
}