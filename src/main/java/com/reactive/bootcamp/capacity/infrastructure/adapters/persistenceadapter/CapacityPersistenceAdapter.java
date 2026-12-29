package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter;

import com.reactive.bootcamp.capacity.domain.enums.CapacitySortField;
import com.reactive.bootcamp.capacity.domain.enums.SortDirection;
import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.domain.model.PageModel;
import com.reactive.bootcamp.capacity.domain.spi.CapacityPersistencePort;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.CapacityEntity;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.mapper.CapacityEntityMapper;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.repository.CapacityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class CapacityPersistenceAdapter implements CapacityPersistencePort {

    private static final String NAME_PARAM = "name";
    private static final String NAME_ALREADY_EXISTS = "Capacity name already exists";
    private static final String ID_PROPERTY = "id";
    private static final String NAME_PROPERTY = "name";
    private static final String TECHNOLOGY_COUNT_PROPERTY = "technologyCount";

    private final CapacityRepository capacityRepository;
    private final CapacityEntityMapper capacityEntityMapper;

    @Override
    public Mono<Capacity> save(Capacity capacity) {
        return capacityRepository.save(capacityEntityMapper.toEntity(capacity))
                .map(capacityEntityMapper::toModel)
                .onErrorMap(DuplicateKeyException.class, ex -> new BusinessException(
                        TechnicalMessage.ALREADY_EXISTS, NAME_ALREADY_EXISTS, NAME_PARAM))
                .onErrorMap(DataAccessException.class, ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return capacityRepository.deleteById(id)
                .doOnError(ex -> log.error("Error deleting capacity with id: {}", id, ex))
                .onErrorMap(DataAccessException.class, ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
    }

    @Override
    public Mono<PageModel<Capacity>> findPage(int page, int size, CapacitySortField sortBy,
                                              SortDirection direction) {
        PageRequest pageRequest = PageRequest.of(page, size, buildSort(sortBy, direction));

        return capacityRepository.findBy(Example.of(new CapacityEntity()), query -> query.page(pageRequest))
                .map(entities -> new PageModel<>(
                        entities.map(capacityEntityMapper::toModel).getContent(),
                        page, size, entities.getTotalElements()))
                .onErrorMap(DataAccessException.class, ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
    }

    @Override
    public Mono<Long> countByIds(Set<Long> ids) {
        return capacityRepository.countByIdIn(ids)
                .onErrorMap(DataAccessException.class, ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
    }

    private Sort buildSort(CapacitySortField sortBy, SortDirection direction) {
        String property = switch (sortBy) {
            case NAME -> NAME_PROPERTY;
            case TECHNOLOGY_COUNT -> TECHNOLOGY_COUNT_PROPERTY;
        };

        return Sort.by(Sort.Direction.valueOf(direction.name()), property)
                .and(Sort.by(ID_PROPERTY));
    }
}