package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.capacity.domain.api.CapacityServicePort;
import com.reactive.bootcamp.capacity.domain.enums.CapacitySortField;
import com.reactive.bootcamp.capacity.domain.enums.SortDirection;
import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.domain.model.CapacityDetail;
import com.reactive.bootcamp.capacity.domain.model.PageModel;
import com.reactive.bootcamp.capacity.domain.model.builder.PageModelBuilder;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.CapacityPageResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.mapper.CapacityMapper;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.util.APIResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.util.ErrorDTO;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.reactive.function.server.MockServerRequest;
import org.springframework.web.reactive.function.server.EntityResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityBuilder.aCapacity;
import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityDetailBuilder.aCapacityDetail;
import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder.CapacityPageResponseBuilder.aCapacityPageResponse;
import static com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder.CapacityRequestBuilder.aCapacityRequest;
import static com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder.CapacityResponseBuilder.aCapacityResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CapacityHandlerTest {

    private static final CapacityRequest VALID_REQUEST = aCapacityRequest().build();
    private static final Capacity NEW_CAPACITY = aCapacity().withId(null).build();
    private static final Capacity REGISTERED_CAPACITY = aCapacity().build();
    private static final CapacityResponse CAPACITY_RESPONSE = aCapacityResponse().build();
    private static final TechnicalException TECHNICAL_ERROR = new TechnicalException(
            new IllegalStateException("Connection refused"), TechnicalMessage.INTERNAL_ERROR);
    private static final PageModel<CapacityDetail> CAPACITIES_PAGE = PageModelBuilder.<CapacityDetail>aPageModel()
            .withContent(List.of(aCapacityDetail().build()))
            .build();
    private static final CapacityPageResponse PAGE_RESPONSE = aCapacityPageResponse().build();

    @Mock
    private CapacityServicePort capacityServicePort;

    @Spy
    private CapacityMapper capacityMapper = Mappers.getMapper(CapacityMapper.class);

    @Spy
    private RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @InjectMocks
    private CapacityHandler capacityHandler;

    @Test
    void shouldReturnCreatedWithCapacityInBody() {
        when(capacityServicePort.registerCapacity(NEW_CAPACITY)).thenReturn(Mono.just(REGISTERED_CAPACITY));
        MockServerRequest request = createRequest(Mono.just(VALID_REQUEST));

        StepVerifier.create(capacityHandler.registerCapacity(request))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    assertEquals(HttpStatus.CREATED, response.statusCode());
                    assertEquals(CAPACITY_RESPONSE, entityResponse.entity());
                })
                .verifyComplete();
    }

    @Test
    void shouldReturnBadRequestWithTechnologyMessageInBody() {
        when(capacityServicePort.registerCapacity(NEW_CAPACITY))
                .thenReturn(Mono.error(new BusinessException(TechnicalMessage.INVALID_PARAMETERS,
                        "One or more technologies do not exist", "technologyId")));
        MockServerRequest request = createRequest(Mono.just(VALID_REQUEST));

        StepVerifier.create(capacityHandler.registerCapacity(request))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    APIResponse body = assertInstanceOf(APIResponse.class, entityResponse.entity());
                    assertEquals(HttpStatus.BAD_REQUEST, response.statusCode());
                    assertEquals(List.of(new ErrorDTO(
                            400, "technologyId", "One or more technologies do not exist")), body.errors());
                })
                .verifyComplete();
    }

    @Test
    void shouldReturnBadRequestWhenFieldsAreInvalid() {
        MockServerRequest request = createRequest(Mono.just(aCapacityRequest().withName("").build()));

        StepVerifier.create(capacityHandler.registerCapacity(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();

        verifyNoInteractions(capacityServicePort);
    }

    @Test
    void shouldReturnBadRequestWhenBodyCannotBeRead() {
        MockServerRequest request = createRequest(
                Mono.error(new ServerWebInputException("Failed to read HTTP message")));

        StepVerifier.create(capacityHandler.registerCapacity(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();

        verifyNoInteractions(capacityServicePort);
    }

    @Test
    void shouldReturnBadRequestWhenBodyIsMissing() {
        MockServerRequest request = createRequest(Mono.empty());

        StepVerifier.create(capacityHandler.registerCapacity(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();

        verifyNoInteractions(capacityServicePort);
    }

    @Test
    void shouldReturnConflictWhenNameAlreadyExists() {
        when(capacityServicePort.registerCapacity(NEW_CAPACITY))
                .thenReturn(Mono.error(new BusinessException(
                        TechnicalMessage.ALREADY_EXISTS, "Capacity name already exists", "name")));
        MockServerRequest request = createRequest(Mono.just(VALID_REQUEST));

        StepVerifier.create(capacityHandler.registerCapacity(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.CONFLICT))
                .verifyComplete();
    }

    @Test
    void shouldReturnInternalErrorWhenServiceFails() {
        when(capacityServicePort.registerCapacity(NEW_CAPACITY))
                .thenReturn(Mono.error(TECHNICAL_ERROR));
        MockServerRequest request = createRequest(Mono.just(VALID_REQUEST));

        StepVerifier.create(capacityHandler.registerCapacity(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.INTERNAL_SERVER_ERROR))
                .verifyComplete();
    }

    @Test
    void shouldReturnOkWithPageInBody() {
        when(capacityServicePort.listCapacities(0, 10, CapacitySortField.NAME, SortDirection.ASC))
                .thenReturn(Mono.just(CAPACITIES_PAGE));

        StepVerifier.create(capacityHandler.listCapacities(MockServerRequest.builder().build()))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    assertEquals(HttpStatus.OK, response.statusCode());
                    assertEquals(PAGE_RESPONSE, entityResponse.entity());
                })
                .verifyComplete();
    }

    @Test
    void shouldSendQueryParamsToService() {
        when(capacityServicePort.listCapacities(2, 5, CapacitySortField.TECHNOLOGY_COUNT, SortDirection.DESC))
                .thenReturn(Mono.just(CAPACITIES_PAGE));
        MockServerRequest request = MockServerRequest.builder()
                .queryParam("page", "2")
                .queryParam("size", "5")
                .queryParam("sortBy", "technologyCount")
                .queryParam("direction", "desc")
                .build();

        StepVerifier.create(capacityHandler.listCapacities(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.OK))
                .verifyComplete();
    }

    @Test
    void shouldReturnBadRequestWhenQueryParamsAreInvalid() {
        MockServerRequest request = MockServerRequest.builder().queryParam("size", "0").build();

        StepVerifier.create(capacityHandler.listCapacities(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();

        verifyNoInteractions(capacityServicePort);
    }

    @Test
    void shouldReturnInternalErrorWhenListFails() {
        when(capacityServicePort.listCapacities(0, 10, CapacitySortField.NAME, SortDirection.ASC))
                .thenReturn(Mono.error(TECHNICAL_ERROR));

        StepVerifier.create(capacityHandler.listCapacities(MockServerRequest.builder().build()))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.INTERNAL_SERVER_ERROR))
                .verifyComplete();
    }

    private MockServerRequest createRequest(Mono<CapacityRequest> body) {
        return MockServerRequest.builder().body(body);
    }
}