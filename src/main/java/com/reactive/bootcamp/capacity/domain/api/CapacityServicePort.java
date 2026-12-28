package com.reactive.bootcamp.capacity.domain.api;

import com.reactive.bootcamp.capacity.domain.model.Capacity;
import reactor.core.publisher.Mono;

public interface CapacityServicePort {
    Mono<Capacity> registerCapacity(Capacity capacity);
}