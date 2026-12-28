package com.reactive.bootcamp.capacity.domain.usecase;

import com.reactive.bootcamp.capacity.domain.api.CapacityServicePort;
import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.domain.spi.CapacityPersistencePort;
import com.reactive.bootcamp.capacity.domain.spi.TechnologyGateway;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.List;

@RequiredArgsConstructor
public class CapacityUseCase implements CapacityServicePort {

    private final CapacityPersistencePort capacityPersistencePort;
    private final TechnologyGateway technologyGateway;

    @Override
    public Mono<Capacity> registerCapacity(Capacity capacity) {
        return capacityPersistencePort.save(capacity)
                .flatMap(savedCapacity -> associateTechnologies(savedCapacity, capacity.technologyIds()));
    }

    private Mono<Capacity> associateTechnologies(Capacity savedCapacity, List<Long> technologyIds) {
        return technologyGateway.associateTechnologies(savedCapacity.id(), technologyIds)
                .onErrorResume(error -> undoRegistration(savedCapacity.id(), error))
                .thenReturn(new Capacity(
                        savedCapacity.id(), savedCapacity.name(), savedCapacity.description(), technologyIds));
    }

    private Mono<Void> undoRegistration(Long capacityId, Throwable error) {
        return capacityPersistencePort.deleteById(capacityId)
                .onErrorComplete()
                .then(Mono.error(error));
    }
}