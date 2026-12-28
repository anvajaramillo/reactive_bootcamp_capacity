package com.reactive.bootcamp.capacity.domain.spi;

import reactor.core.publisher.Mono;

import java.util.List;

public interface TechnologyGateway {
    Mono<Void> associateTechnologies(Long capacityId, List<Long> technologyIds);
}