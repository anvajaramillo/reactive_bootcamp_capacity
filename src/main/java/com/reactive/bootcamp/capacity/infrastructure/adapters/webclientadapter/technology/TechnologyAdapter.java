package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology;

import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.domain.spi.TechnologyGateway;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.TechnologyCapacitiesRequest;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.TechnologyCapacityRequest;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.TechnologyErrorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TechnologyAdapter implements TechnologyGateway {

    private static final String TECHNOLOGY_CAPACITIES_PATH = "/technologies/capacities";

    private final WebClient technologyWebClient;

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
                .onErrorMap(ex -> !(ex instanceof BusinessException), ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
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
}
