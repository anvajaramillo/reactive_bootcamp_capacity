package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology;

import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.domain.model.CapacityTechnologies;
import com.reactive.bootcamp.capacity.domain.spi.TechnologyGateway;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.CapacityTechnologiesResponse;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.TechnologyCapacitiesRequest;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.TechnologyCapacityRequest;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.TechnologyErrorResponse;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.mapper.CapacityTechnologiesMapper;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.bulkhead.operator.BulkheadOperator;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.retry.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TechnologyAdapter implements TechnologyGateway {

    private static final String TECHNOLOGY_CAPACITIES_PATH = "/technologies/capacities";
    private static final String CAPACITY_IDS_PARAM = "capacityIds";

    private final WebClient technologyWebClient;
    private final CircuitBreaker technologyCircuitBreaker;
    private final Bulkhead technologyBulkhead;
    private final Retry technologyRetry;
    private final CapacityTechnologiesMapper capacityTechnologiesMapper;

    @Override
    public Mono<Void> associateTechnologies(Long capacityId, List<Long> technologyIds) {
        return technologyWebClient.post()
                .uri(TECHNOLOGY_CAPACITIES_PATH)
                .bodyValue(buildRequest(capacityId, technologyIds))
                .retrieve()
                .onStatus(HttpStatus.BAD_REQUEST::equals,
                        response -> toBusinessException(response, TechnicalMessage.INVALID_PARAMETERS))
                .onStatus(HttpStatus.CONFLICT::equals,
                        response -> toBusinessException(response, TechnicalMessage.ALREADY_EXISTS))
                .toBodilessEntity()
                .then()
                .transformDeferred(CircuitBreakerOperator.of(technologyCircuitBreaker))
                .transformDeferred(BulkheadOperator.of(technologyBulkhead))
                .onErrorMap(ex -> !(ex instanceof BusinessException), ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
    }

    @Override
    public Flux<CapacityTechnologies> findTechnologiesByCapacityIds(List<Long> capacityIds) {
        return technologyWebClient.get()
                .uri(uriBuilder -> uriBuilder.path(TECHNOLOGY_CAPACITIES_PATH)
                        .queryParam(CAPACITY_IDS_PARAM, joinIds(capacityIds))
                        .build())
                .retrieve()
                .bodyToFlux(CapacityTechnologiesResponse.class)
                .map(capacityTechnologiesMapper::toModel)
                .collectList()
                .transformDeferred(CircuitBreakerOperator.of(technologyCircuitBreaker))
                .transformDeferred(BulkheadOperator.of(technologyBulkhead))
                .transformDeferred(RetryOperator.of(technologyRetry))
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR))
                .flatMapIterable(Function.identity());
    }

    @Override
    public Mono<Void> deleteTechnologiesByCapacityIds(List<Long> capacityIds) {
        return technologyWebClient.delete()
                .uri(uriBuilder -> uriBuilder.path(TECHNOLOGY_CAPACITIES_PATH)
                        .queryParam(CAPACITY_IDS_PARAM, joinIds(capacityIds))
                        .build())
                .retrieve()
                .toBodilessEntity()
                .then()
                .transformDeferred(CircuitBreakerOperator.of(technologyCircuitBreaker))
                .transformDeferred(BulkheadOperator.of(technologyBulkhead))
                .transformDeferred(RetryOperator.of(technologyRetry))
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR));
    }

    private TechnologyCapacitiesRequest buildRequest(Long capacityId, List<Long> technologyIds) {
        return new TechnologyCapacitiesRequest(technologyIds.stream()
                .map(technologyId -> new TechnologyCapacityRequest(technologyId, capacityId))
                .toList());
    }

    private Mono<Throwable> toBusinessException(ClientResponse response, TechnicalMessage technicalMessage) {
        return response.bodyToMono(TechnologyErrorResponse.class)
                .map(body -> body.errors().getFirst())
                .map(error -> new BusinessException(technicalMessage, error.message(), error.param()));
    }

    private String joinIds(List<Long> ids) {
        return ids.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }
}