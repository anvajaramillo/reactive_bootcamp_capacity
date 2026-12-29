package com.reactive.bootcamp.capacity.domain.spi;

import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import reactor.core.publisher.Flux;

import java.util.List;

public interface CapacityBootcampPersistencePort {
    Flux<CapacityBootcamp> saveAll(List<CapacityBootcamp> capacityBootcamps);
}