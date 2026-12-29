package com.reactive.bootcamp.capacity.domain.api;

import com.reactive.bootcamp.capacity.domain.enums.CapacitySortField;
import com.reactive.bootcamp.capacity.domain.enums.SortDirection;
import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.domain.model.CapacityDetail;
import com.reactive.bootcamp.capacity.domain.model.PageModel;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface CapacityServicePort {
    Mono<Capacity> registerCapacity(Capacity capacity);
    Mono<PageModel<CapacityDetail>> listCapacities(int page, int size, CapacitySortField sortBy, SortDirection direction);
    Mono<Long> countByIds(Set<Long> ids);
}