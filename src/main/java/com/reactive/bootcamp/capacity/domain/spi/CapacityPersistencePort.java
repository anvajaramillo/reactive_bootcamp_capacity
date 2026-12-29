package com.reactive.bootcamp.capacity.domain.spi;

import com.reactive.bootcamp.capacity.domain.enums.CapacitySortField;
import com.reactive.bootcamp.capacity.domain.enums.SortDirection;
import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.domain.model.PageModel;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface CapacityPersistencePort {
    Mono<Capacity> save(Capacity capacity);
    Mono<Void> deleteById(Long id);
    Mono<PageModel<Capacity>> findPage(int page, int size, CapacitySortField sortBy, SortDirection direction);
    Mono<Long> countByIds(Set<Long> ids);
}