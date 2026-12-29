package com.reactive.bootcamp.capacity.domain.usecase;

import com.reactive.bootcamp.capacity.domain.api.CapacityBootcampServicePort;
import com.reactive.bootcamp.capacity.domain.api.CapacityServicePort;
import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import com.reactive.bootcamp.capacity.domain.spi.CapacityBootcampPersistencePort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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

    private boolean hasRepeatedCapacities(List<CapacityBootcamp> capacityBootcamps) {
        return capacityBootcamps.stream().distinct().count() < capacityBootcamps.size();
    }

    private boolean hasValidCapacityCount(List<CapacityBootcamp> capacityBootcamps) {
        return !capacityBootcamps.isEmpty() && capacityBootcamps.stream()
                .collect(Collectors.groupingBy(CapacityBootcamp::bootcampId, Collectors.counting()))
                .values().stream()
                .allMatch(capacities -> capacities <= MAX_CAPACITIES);
    }
}