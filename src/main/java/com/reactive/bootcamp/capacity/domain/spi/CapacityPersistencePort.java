package com.reactive.bootcamp.capacity.domain.spi;

import com.reactive.bootcamp.capacity.domain.model.Capacity;
import reactor.core.publisher.Mono;

public interface CapacityPersistencePort {
    Mono<Capacity> save(Capacity capacity);
    Mono<Void> deleteById(Long id);
}