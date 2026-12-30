package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter;

import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import com.reactive.bootcamp.capacity.domain.spi.CapacityBootcampPersistencePort;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.mapper.CapacityBootcampEntityMapper;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.repository.CapacityBootcampRepository;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.repository.CapacityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class CapacityBootcampPersistenceAdapter implements CapacityBootcampPersistencePort {

    private static final String CAPACITY_ID_PARAM = "capacityId";
    private static final String RELATION_ALREADY_EXISTS = "Capacity is already associated with the bootcamp";

    private final CapacityBootcampRepository capacityBootcampRepository;
    private final CapacityRepository capacityRepository;
    private final CapacityBootcampEntityMapper capacityBootcampEntityMapper;

    @Override
    @Transactional
    public Flux<CapacityBootcamp> saveAll(List<CapacityBootcamp> capacityBootcamps) {
        return capacityBootcampRepository.saveAll(capacityBootcampEntityMapper.toEntities(capacityBootcamps))
                .map(capacityBootcampEntityMapper::toModel)
                .onErrorMap(DuplicateKeyException.class, ex -> new BusinessException(
                        TechnicalMessage.ALREADY_EXISTS, RELATION_ALREADY_EXISTS, CAPACITY_ID_PARAM))
                .onErrorMap(DataAccessException.class, ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
    }

    @Override
    public Flux<CapacityBootcamp> findCapacitiesByBootcampIds(Set<Long> bootcampIds) {
        return capacityBootcampRepository.findCapacitiesByBootcampIds(bootcampIds)
                .map(capacityBootcampEntityMapper::toModel)
                .onErrorMap(DataAccessException.class, ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
    }

    @Override
    public Flux<Long> findExclusiveCapacityIds(Long bootcampId) {
        return capacityBootcampRepository.findExclusiveCapacityIds(bootcampId)
                .onErrorMap(DataAccessException.class, ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
    }

    @Override
    @Transactional
    public Mono<Void> deleteByBootcampId(Long bootcampId, List<Long> exclusiveCapacityIds) {
        return capacityBootcampRepository.deleteByBootcampId(bootcampId)
                .then(Mono.defer(() -> deleteUnusedCapacities(exclusiveCapacityIds)))
                .onErrorMap(DataAccessException.class, ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
    }

    private Mono<Void> deleteUnusedCapacities(List<Long> capacityIds) {
        return capacityIds.isEmpty()
                ? Mono.empty()
                : capacityRepository.deleteUnusedByIds(capacityIds);
    }
}