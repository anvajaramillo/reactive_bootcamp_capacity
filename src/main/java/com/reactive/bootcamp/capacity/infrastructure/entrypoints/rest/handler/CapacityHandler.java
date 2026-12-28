package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.capacity.domain.api.CapacityServicePort;
import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.factory.ResponseFactory;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.mapper.CapacityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class CapacityHandler {

    private final CapacityServicePort capacityServicePort;
    private final CapacityMapper capacityMapper;
    private final RequestHelper requestHelper;

    public Mono<ServerResponse> registerCapacity(ServerRequest request) {
        String messageId = requestHelper.getMessageId(request);
        return requestHelper.getValidBody(request, CapacityRequest.class)
                .map(capacityMapper::toModel)
                .flatMap(capacityServicePort::registerCapacity)
                .map(capacityMapper::toResponse)
                .flatMap(response -> ResponseFactory.buildSuccessResponse(
                        TechnicalMessage.CREATED, messageId, response))
                .onErrorResume(ex -> ErrorHandler.handle(ex, messageId));
    }
}