package com.reactive.bootcamp.capacity.domain.spi;

import com.reactive.bootcamp.capacity.domain.model.CapacityTechnologies;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface TechnologyGateway {
    Mono<Void> associateTechnologies(Long capacityId, List<Long> technologyIds);
    Flux<CapacityTechnologies> findTechnologiesByCapacityIds(List<Long> capacityIds);
    Mono<Void> deleteTechnologiesByCapacityIds(List<Long> capacityIds);
}