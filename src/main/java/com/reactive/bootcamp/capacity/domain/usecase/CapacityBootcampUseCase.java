package com.reactive.bootcamp.capacity.domain.usecase;

import com.reactive.bootcamp.capacity.domain.api.CapacityBootcampServicePort;
import com.reactive.bootcamp.capacity.domain.api.CapacityServicePort;
import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.model.BootcampCapacities;
import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import com.reactive.bootcamp.capacity.domain.model.CapacityDetail;
import com.reactive.bootcamp.capacity.domain.model.CapacityTechnologies;
import com.reactive.bootcamp.capacity.domain.model.Technology;
import com.reactive.bootcamp.capacity.domain.spi.CapacityBootcampPersistencePort;
import com.reactive.bootcamp.capacity.domain.spi.TechnologyGateway;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.reactive.bootcamp.capacity.domain.model.CapacityDetail.aCapacityDetail;

@RequiredArgsConstructor
public class CapacityBootcampUseCase implements CapacityBootcampServicePort {

    private static final int MIN_CAPACITIES = 1;
    private static final int MAX_CAPACITIES = 4;
    private static final String CAPACITY_ID_PARAM = "capacityId";
    private static final String CAPACITY_BOOTCAMPS_PARAM = "capacityBootcamps";
    private static final String CAPACITIES_NOT_FOUND = "One or more capacities do not exist";
    private static final String INVALID_CAPACITY_COUNT = "Each bootcamp must have between "
            + MIN_CAPACITIES + " and " + MAX_CAPACITIES + " capacities";
    private static final String REPEATED_CAPACITIES = "A bootcamp must not have repeated capacities";

    private final CapacityServicePort capacityServicePort;
    private final CapacityBootcampPersistencePort capacityBootcampPersistencePort;
    private final TechnologyGateway technologyGateway;

    @Override
    public Flux<CapacityBootcamp> registerCapacityBootcamps(List<CapacityBootcamp> capacityBootcamps) {
        if (hasRepeatedCapacities(capacityBootcamps)) {
            return Flux.error(() -> new BusinessException(
                    TechnicalMessage.INVALID_PARAMETERS, REPEATED_CAPACITIES, CAPACITY_BOOTCAMPS_PARAM));
        }
        if (!hasValidCapacityCount(capacityBootcamps)) {
            return Flux.error(() -> new BusinessException(
                    TechnicalMessage.INVALID_PARAMETERS, INVALID_CAPACITY_COUNT, CAPACITY_BOOTCAMPS_PARAM));
        }

        Set<Long> capacityIds = capacityBootcamps.stream()
                .map(CapacityBootcamp::capacityId)
                .collect(Collectors.toSet());

        return capacityServicePort.countByIds(capacityIds)
                .filter(count -> count == capacityIds.size())
                .switchIfEmpty(Mono.error(() -> new BusinessException(
                        TechnicalMessage.INVALID_PARAMETERS, CAPACITIES_NOT_FOUND, CAPACITY_ID_PARAM)))
                .flatMapMany(count -> capacityBootcampPersistencePort.saveAll(capacityBootcamps));
    }

    @Override
    public Flux<BootcampCapacities> findCapacitiesByBootcampIds(Set<Long> bootcampIds) {
        return capacityBootcampPersistencePort.findCapacitiesByBootcampIds(bootcampIds)
                .collectList()
                .filter(capacityBootcamps -> !capacityBootcamps.isEmpty())
                .flatMapMany(this::addTechnologies);
    }

    @Override
    public Mono<Void> deleteCapacitiesByBootcampId(Long bootcampId) {
        return capacityBootcampPersistencePort.findExclusiveCapacityIds(bootcampId)
                .collectList()
                .flatMap(capacityIds -> deleteTechnologies(capacityIds)
                        .then(Mono.defer(() -> capacityBootcampPersistencePort.deleteByBootcampId(
                                bootcampId, capacityIds))));
    }

    private boolean hasRepeatedCapacities(List<CapacityBootcamp> capacityBootcamps) {
        return capacityBootcamps.stream().distinct().count() < capacityBootcamps.size();
    }

    private boolean hasValidCapacityCount(List<CapacityBootcamp> capacityBootcamps) {
        return !capacityBootcamps.isEmpty() && capacityBootcamps.stream()
                .collect(Collectors.groupingBy(CapacityBootcamp::bootcampId, Collectors.counting()))
                .values().stream()
                .allMatch(capacities -> capacities <= MAX_CAPACITIES);
    }

    private Mono<Void> deleteTechnologies(List<Long> capacityIds) {
        return capacityIds.isEmpty()
                ? Mono.empty()
                : technologyGateway.deleteTechnologiesByCapacityIds(capacityIds);
    }

    private Flux<BootcampCapacities> addTechnologies(List<CapacityBootcamp> capacityBootcamps) {
        Map<Long, List<CapacityBootcamp>> capacitiesByBootcampId = capacityBootcamps.stream()
                .collect(Collectors.groupingBy(CapacityBootcamp::bootcampId, HashMap::new, Collectors.toList()));
        Mono<Map<Long, List<Technology>>> technologiesByCapacityId =
                technologyGateway.findTechnologiesByCapacityIds(getCapacityIds(capacityBootcamps))
                        .collectMap(CapacityTechnologies::capacityId, CapacityTechnologies::technologies);

        return technologiesByCapacityId
                .flatMapMany(technologiesByCapacity ->
                        Flux.fromIterable(capacitiesByBootcampId.entrySet())
                                .map(bootcamp -> toBootcampCapacities(
                                        bootcamp.getKey(), bootcamp.getValue(), technologiesByCapacity)));
    }

    private List<Long> getCapacityIds(List<CapacityBootcamp> capacityBootcamps) {
        return capacityBootcamps.stream()
                .map(CapacityBootcamp::capacityId)
                .distinct()
                .toList();
    }

    private BootcampCapacities toBootcampCapacities(Long bootcampId, List<CapacityBootcamp> bootcampsByCapacity,
                                                    Map<Long, List<Technology>> technologiesByCapacity) {
        List<CapacityDetail> capacities = bootcampsByCapacity.stream()
                .map(relation -> aCapacityDetail(relation,
                        technologiesByCapacity.getOrDefault(relation.capacityId(), List.of())))
                .toList();

        return new BootcampCapacities(bootcampId, capacities);
    }
}