package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.capacity.domain.api.CapacityBootcampServicePort;
import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.BootcampIdsRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampsRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.factory.ResponseFactory;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.mapper.CapacityBootcampMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class CapacityBootcampHandler {

    private static final String BOOTCAMP_IDS_PARAM = "bootcampIds";

    private final CapacityBootcampServicePort capacityBootcampServicePort;
    private final CapacityBootcampMapper capacityBootcampMapper;
    private final RequestHelper requestHelper;

    public Mono<ServerResponse> registerCapacityBootcamps(ServerRequest request) {
        String messageId = requestHelper.getMessageId(request);
        return requestHelper.getValidBody(request, CapacityBootcampsRequest.class)
                .map(body -> capacityBootcampMapper.toModels(body.capacityBootcamps()))
                .flatMapMany(capacityBootcampServicePort::registerCapacityBootcamps)
                .map(capacityBootcampMapper::toResponse)
                .collectList()
                .flatMap(response -> ResponseFactory.buildSuccessResponse(
                        TechnicalMessage.CREATED, messageId, response))
                .onErrorResume(ex -> ErrorHandler.handle(ex, messageId));
    }

    public Mono<ServerResponse> findCapacitiesByBootcampIds(ServerRequest request) {
        String messageId = requestHelper.getMessageId(request);
        return Mono.fromCallable(() -> new BootcampIdsRequest(
                        requestHelper.getQueryIds(request, BOOTCAMP_IDS_PARAM)))
                .doOnNext(requestHelper::validate)
                .flatMapMany(idsRequest -> capacityBootcampServicePort.findCapacitiesByBootcampIds(
                        idsRequest.bootcampIds()))
                .map(capacityBootcampMapper::toResponse)
                .collectList()
                .flatMap(response -> ResponseFactory.buildSuccessResponse(
                        TechnicalMessage.OK, messageId, response))
                .onErrorResume(ex -> ErrorHandler.handle(ex, messageId));
    }
}