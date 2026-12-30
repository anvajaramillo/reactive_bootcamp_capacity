package com.reactive.bootcamp.capacity.domain.spi;

import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;

public interface CapacityBootcampPersistencePort {
    Flux<CapacityBootcamp> saveAll(List<CapacityBootcamp> capacityBootcamps);
    Flux<CapacityBootcamp> findCapacitiesByBootcampIds(Set<Long> bootcampIds);
    Flux<Long> findExclusiveCapacityIds(Long bootcampId);
    Mono<Void> deleteByBootcampId(Long bootcampId, List<Long> exclusiveCapacityIds);
}