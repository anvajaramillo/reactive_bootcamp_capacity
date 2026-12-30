package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.capacity.domain.api.CapacityBootcampServicePort;
import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.domain.model.BootcampCapacities;
import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.BootcampCapacitiesResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampsRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.mapper.CapacityBootcampMapper;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.util.APIResponse;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.reactive.function.server.MockServerRequest;
import org.springframework.web.reactive.function.server.EntityResponse;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static com.reactive.bootcamp.capacity.domain.model.builder.BootcampCapacitiesBuilder.aBootcampCapacities;
import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityBootcampBuilder.aCapacityBootcamp;
import static com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder.BootcampCapacitiesResponseBuilder.aBootcampCapacitiesResponse;
import static com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder.CapacityBootcampResponseBuilder.aCapacityBootcampResponse;
import static com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder.CapacityBootcampsRequestBuilder.aCapacityBootcampsRequest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CapacityBootcampHandlerTest {

    private static final CapacityBootcampsRequest VALID_REQUEST = aCapacityBootcampsRequest().build();
    private static final CapacityBootcampsRequest INVALID_REQUEST = aCapacityBootcampsRequest()
            .withCapacityBootcamps(null)
            .build();
    private static final List<CapacityBootcamp> NEW_RELATIONS = List.of(aCapacityBootcamp().withId(null).build());
    private static final CapacityBootcamp SAVED_RELATION = aCapacityBootcamp().build();
    private static final List<CapacityBootcampResponse> RELATIONS_RESPONSE = List.of(
            aCapacityBootcampResponse().build());
    private static final TechnicalException TECHNICAL_ERROR = new TechnicalException(
            new IllegalStateException("Connection refused"), TechnicalMessage.INTERNAL_ERROR);
    private static final String BOOTCAMP_IDS_PARAM = "bootcampIds";
    private static final Set<Long> BOOTCAMP_IDS = Set.of(1L, 2L);
    private static final BootcampCapacities BOOTCAMP_CAPACITIES = aBootcampCapacities().build();
    private static final List<BootcampCapacitiesResponse> CAPACITIES_RESPONSE = List.of(
            aBootcampCapacitiesResponse().build());
    private static final String BOOTCAMP_ID_PARAM = "bootcampId";
    private static final Long BOOTCAMP_ID = 1L;

    @Mock
    private CapacityBootcampServicePort capacityBootcampServicePort;

    @Spy
    private CapacityBootcampMapper capacityBootcampMapper = Mappers.getMapper(CapacityBootcampMapper.class);

    @Spy
    private RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @InjectMocks
    private CapacityBootcampHandler capacityBootcampHandler;

    @Test
    void shouldReturnCreatedWithRelationsInBody() {
        when(capacityBootcampServicePort.registerCapacityBootcamps(NEW_RELATIONS))
                .thenReturn(Flux.just(SAVED_RELATION));
        MockServerRequest request = createRequest(Mono.just(VALID_REQUEST));

        StepVerifier.create(capacityBootcampHandler.registerCapacityBootcamps(request))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    assertEquals(HttpStatus.CREATED, response.statusCode());
                    assertEquals(RELATIONS_RESPONSE, entityResponse.entity());
                })
                .verifyComplete();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("businessErrors")
    void shouldReturnBusinessErrorInBody(HttpStatus status, TechnicalMessage technicalMessage,
                                         String param, String message) {
        when(capacityBootcampServicePort.registerCapacityBootcamps(NEW_RELATIONS))
                .thenReturn(Flux.error(new BusinessException(technicalMessage, message, param)));
        MockServerRequest request = createRequest(Mono.just(VALID_REQUEST));

        StepVerifier.create(capacityBootcampHandler.registerCapacityBootcamps(request))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    APIResponse body = assertInstanceOf(APIResponse.class, entityResponse.entity());
                    assertEquals(status, response.statusCode());
                    assertEquals(param, body.errors().getFirst().param());
                    assertEquals(message, body.errors().getFirst().message());
                })
                .verifyComplete();
    }

    @Test
    void shouldReturnBadRequestWhenFieldsAreInvalid() {
        MockServerRequest request = createRequest(Mono.just(INVALID_REQUEST));

        StepVerifier.create(capacityBootcampHandler.registerCapacityBootcamps(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();

        verifyNoInteractions(capacityBootcampServicePort);
    }

    @Test
    void shouldReturnBadRequestWhenBodyIsMissing() {
        MockServerRequest request = createRequest(Mono.empty());

        StepVerifier.create(capacityBootcampHandler.registerCapacityBootcamps(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();

        verifyNoInteractions(capacityBootcampServicePort);
    }

    @Test
    void shouldReturnInternalErrorWhenServiceFails() {
        when(capacityBootcampServicePort.registerCapacityBootcamps(NEW_RELATIONS))
                .thenReturn(Flux.error(TECHNICAL_ERROR));
        MockServerRequest request = createRequest(Mono.just(VALID_REQUEST));

        StepVerifier.create(capacityBootcampHandler.registerCapacityBootcamps(request))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.INTERNAL_SERVER_ERROR))
                .verifyComplete();
    }

    @ParameterizedTest
    @ValueSource(strings = {"1,2", "1,2,1"})
    void shouldReturnOkWithCapacitiesInBody(String bootcampIds) {
        when(capacityBootcampServicePort.findCapacitiesByBootcampIds(BOOTCAMP_IDS))
                .thenReturn(Flux.just(BOOTCAMP_CAPACITIES));

        StepVerifier.create(findCapacities(bootcampIds))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    assertEquals(HttpStatus.OK, response.statusCode());
                    assertEquals(CAPACITIES_RESPONSE, entityResponse.entity());
                })
                .verifyComplete();
    }

    @Test
    void shouldReturnEmptyListWhenBootcampsHaveNoCapacities() {
        when(capacityBootcampServicePort.findCapacitiesByBootcampIds(BOOTCAMP_IDS)).thenReturn(Flux.empty());

        StepVerifier.create(findCapacities("1,2"))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    assertEquals(HttpStatus.OK, response.statusCode());
                    assertEquals(List.of(), entityResponse.entity());
                })
                .verifyComplete();
    }

    @Test
    void shouldReturnBadRequestWhenBootcampIdsAreNotNumbers() {
        StepVerifier.create(findCapacities("1,a"))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();

        verifyNoInteractions(capacityBootcampServicePort);
    }

    @Test
    void shouldReturnInternalErrorWhenCapacitiesCannotBeFound() {
        when(capacityBootcampServicePort.findCapacitiesByBootcampIds(BOOTCAMP_IDS))
                .thenReturn(Flux.error(TECHNICAL_ERROR));

        StepVerifier.create(findCapacities("1,2"))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.INTERNAL_SERVER_ERROR))
                .verifyComplete();
    }

    @Test
    void shouldReturnNoContentWithoutBodyWhenCapacitiesAreDeleted() {
        when(capacityBootcampServicePort.deleteCapacitiesByBootcampId(BOOTCAMP_ID)).thenReturn(Mono.empty());

        StepVerifier.create(deleteCapacities("1"))
                .assertNext(response -> {
                    assertEquals(HttpStatus.NO_CONTENT, response.statusCode());
                    assertFalse(response instanceof EntityResponse);
                })
                .verifyComplete();

        verify(capacityBootcampServicePort, times(1)).deleteCapacitiesByBootcampId(BOOTCAMP_ID);
    }

    @Test
    void shouldReturnBadRequestWhenBootcampIdIsNotANumber() {
        StepVerifier.create(deleteCapacities("abc"))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.BAD_REQUEST))
                .verifyComplete();

        verifyNoInteractions(capacityBootcampServicePort);
    }

    @Test
    void shouldReturnInternalErrorWhenCapacitiesCannotBeDeleted() {
        when(capacityBootcampServicePort.deleteCapacitiesByBootcampId(BOOTCAMP_ID))
                .thenReturn(Mono.error(TECHNICAL_ERROR));

        StepVerifier.create(deleteCapacities("1"))
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.INTERNAL_SERVER_ERROR))
                .verifyComplete();
    }

    private static Stream<Arguments> businessErrors() {
        return Stream.of(
                arguments(HttpStatus.BAD_REQUEST, TechnicalMessage.INVALID_PARAMETERS,
                        "capacityId", "One or more capacities do not exist"),
                arguments(HttpStatus.CONFLICT, TechnicalMessage.ALREADY_EXISTS,
                        "capacityId", "Capacity is already associated with the bootcamp"));
    }

    private MockServerRequest createRequest(Mono<CapacityBootcampsRequest> body) {
        return MockServerRequest.builder().body(body);
    }

    private Mono<ServerResponse> findCapacities(String bootcampIds) {
        MockServerRequest request = MockServerRequest.builder()
                .queryParam(BOOTCAMP_IDS_PARAM, bootcampIds)
                .build();

        return capacityBootcampHandler.findCapacitiesByBootcampIds(request);
    }

    private Mono<ServerResponse> deleteCapacities(String bootcampId) {
        MockServerRequest request = MockServerRequest.builder()
                .pathVariable(BOOTCAMP_ID_PARAM, bootcampId)
                .build();

        return capacityBootcampHandler.deleteCapacitiesByBootcampId(request);
    }
}