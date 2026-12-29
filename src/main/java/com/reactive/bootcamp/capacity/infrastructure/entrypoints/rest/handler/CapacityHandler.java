package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.capacity.domain.api.CapacityServicePort;
import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.CapacityListRequest;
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

    private static final String PAGE_PARAM = "page";
    private static final String SIZE_PARAM = "size";
    private static final String SORT_BY_PARAM = "sortBy";
    private static final String DIRECTION_PARAM = "direction";
    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final String DEFAULT_SORT_BY = "name";
    private static final String DEFAULT_DIRECTION = "asc";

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

    public Mono<ServerResponse> listCapacities(ServerRequest request) {
        String messageId = requestHelper.getMessageId(request);
        return Mono.fromCallable(() -> buildListRequest(request))
                .doOnNext(requestHelper::validate)
                .flatMap(listRequest -> capacityServicePort.listCapacities(
                        listRequest.page(),
                        listRequest.size(),
                        capacityMapper.toSortField(listRequest.sortBy()),
                        capacityMapper.toSortDirection(listRequest.direction())))
                .map(capacityMapper::toPageResponse)
                .flatMap(response -> ResponseFactory.buildSuccessResponse(
                        TechnicalMessage.OK, messageId, response))
                .onErrorResume(ex -> ErrorHandler.handle(ex, messageId));
    }

    private CapacityListRequest buildListRequest(ServerRequest request) {
        return new CapacityListRequest(
                requestHelper.getQueryInt(request, PAGE_PARAM, DEFAULT_PAGE),
                requestHelper.getQueryInt(request, SIZE_PARAM, DEFAULT_SIZE),
                request.queryParam(SORT_BY_PARAM).orElse(DEFAULT_SORT_BY),
                request.queryParam(DIRECTION_PARAM).orElse(DEFAULT_DIRECTION));
    }
}