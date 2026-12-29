package com.reactive.bootcamp.capacity.domain.usecase;

import com.reactive.bootcamp.capacity.domain.api.CapacityServicePort;
import com.reactive.bootcamp.capacity.domain.enums.CapacitySortField;
import com.reactive.bootcamp.capacity.domain.enums.SortDirection;
import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.domain.model.CapacityDetail;
import com.reactive.bootcamp.capacity.domain.model.CapacityTechnologies;
import com.reactive.bootcamp.capacity.domain.model.PageModel;
import com.reactive.bootcamp.capacity.domain.model.Technology;
import com.reactive.bootcamp.capacity.domain.spi.CapacityPersistencePort;
import com.reactive.bootcamp.capacity.domain.spi.TechnologyGateway;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RequiredArgsConstructor
public class CapacityUseCase implements CapacityServicePort {

    private final CapacityPersistencePort capacityPersistencePort;
    private final TechnologyGateway technologyGateway;

    @Override
    public Mono<Capacity> registerCapacity(Capacity capacity) {
        return capacityPersistencePort.save(capacity)
                .flatMap(savedCapacity -> associateTechnologies(savedCapacity, capacity.technologyIds()));
    }

    @Override
    public Mono<PageModel<CapacityDetail>> listCapacities(int page, int size, CapacitySortField sortBy,
                                                          SortDirection direction) {
        return capacityPersistencePort.findPage(page, size, sortBy, direction)
                .flatMap(capacities -> addTechnologies(capacities.content())
                        .map(details -> new PageModel<>(details, page, size, capacities.totalElements())));
    }

    @Override
    public Mono<Long> countByIds(Set<Long> ids) {
        return capacityPersistencePort.countByIds(ids);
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

    private Mono<List<CapacityDetail>> addTechnologies(List<Capacity> capacities) {
        if (capacities.isEmpty()) {
            return Mono.just(List.of());
        }

        return technologyGateway.findTechnologiesByCapacityIds(capacities.stream().map(Capacity::id).toList())
                .collectMap(CapacityTechnologies::capacityId, CapacityTechnologies::technologies)
                .map(technologiesByCapacity -> capacities.stream()
                        .map(capacity -> toDetail(capacity, technologiesByCapacity))
                        .toList());
    }

    private CapacityDetail toDetail(Capacity capacity, Map<Long, List<Technology>> technologiesByCapacity) {
        return new CapacityDetail(capacity.id(), capacity.name(), capacity.description(),
                technologiesByCapacity.getOrDefault(capacity.id(), List.of()));
    }
}