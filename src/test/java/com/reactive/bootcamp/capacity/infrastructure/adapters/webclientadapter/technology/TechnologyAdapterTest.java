package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology;

import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.mapper.CapacityTechnologiesMapper;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mapstruct.factory.Mappers;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.reactive.MockClientHttpRequest;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import tools.jackson.databind.json.JsonMapper;

import java.net.ConnectException;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityTechnologiesBuilder.aCapacityTechnologies;
import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.config.TechnologyResilienceConfig.TECHNOLOGY_INSTANCE;
import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder.CapacityTechnologiesResponseBuilder.aCapacityTechnologiesResponse;
import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder.ErrorDetailBuilder.anErrorDetail;
import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder.TechnologyCapacitiesRequestBuilder.aTechnologyCapacitiesRequest;
import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder.TechnologyCapacityRequestBuilder.aTechnologyCapacityRequest;
import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder.TechnologyErrorResponseBuilder.aTechnologyErrorResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class TechnologyAdapterTest {

    private static final JsonMapper JSON_MAPPER = new JsonMapper();
    private static final Long CAPACITY_ID = 1L;
    private static final List<Long> TECHNOLOGY_IDS = List.of(4L, 6L, 7L);
    private static final String EXPECTED_BODY = JSON_MAPPER.writeValueAsString(aTechnologyCapacitiesRequest()
            .withTechnologyCapacities(List.of(
                    aTechnologyCapacityRequest().withTechnologyId(4L).build(),
                    aTechnologyCapacityRequest().withTechnologyId(6L).build(),
                    aTechnologyCapacityRequest().withTechnologyId(7L).build()))
            .build());
    private static final List<Long> CAPACITY_IDS = List.of(1L, 2L);
    private static final String TECHNOLOGIES_BODY = JSON_MAPPER.writeValueAsString(List.of(
            aCapacityTechnologiesResponse().build(),
            aCapacityTechnologiesResponse().withCapacityId(2L).build()));
    private static final RetryConfig SINGLE_ATTEMPT = RetryConfig.custom().maxAttempts(1).build();

    @Test
    void shouldSendAllTechnologiesInOneRequest() {
        AtomicReference<ClientRequest> sentRequest = new AtomicReference<>();
        TechnologyAdapter technologyAdapter = createAdapter(request -> {
            sentRequest.set(request);
            return Mono.just(ClientResponse.create(HttpStatus.CREATED).build());
        });

        StepVerifier.create(technologyAdapter.associateTechnologies(CAPACITY_ID, TECHNOLOGY_IDS))
                .verifyComplete();

        assertEquals(HttpMethod.POST, sentRequest.get().method());
        assertEquals("/technologies/capacities", sentRequest.get().url().getPath());
        StepVerifier.create(readBody(sentRequest.get()))
                .expectNext(EXPECTED_BODY)
                .verifyComplete();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("technologyErrors")
    void shouldReturnBusinessExceptionWithTechnologyMessage(HttpStatus status, TechnicalMessage technicalMessage,
                                                            String param, String message) {
        TechnologyAdapter technologyAdapter = createAdapter(
                request -> Mono.just(createErrorResponse(status, param, message)));

        StepVerifier.create(technologyAdapter.associateTechnologies(CAPACITY_ID, TECHNOLOGY_IDS))
                .expectErrorSatisfies(error -> {
                    BusinessException exception = assertInstanceOf(BusinessException.class, error);
                    assertEquals(technicalMessage, exception.getTechnicalMessage());
                    assertEquals(message, exception.getMessage());
                    assertEquals(param, exception.getParam());
                })
                .verify();
    }

    @Test
    void shouldReturnTechnicalExceptionWhenTechnologyFails() {
        TechnologyAdapter technologyAdapter = createAdapter(
                request -> Mono.just(ClientResponse.create(HttpStatus.INTERNAL_SERVER_ERROR).build()));

        StepVerifier.create(technologyAdapter.associateTechnologies(CAPACITY_ID, TECHNOLOGY_IDS))
                .expectErrorSatisfies(this::assertTechnicalException)
                .verify();
    }

    @Test
    void shouldReturnTechnicalExceptionWhenTechnologyIsUnavailable() {
        TechnologyAdapter technologyAdapter = createAdapter(
                request -> Mono.error(new ConnectException("Connection refused")));

        StepVerifier.create(technologyAdapter.associateTechnologies(CAPACITY_ID, TECHNOLOGY_IDS))
                .expectErrorSatisfies(this::assertTechnicalException)
                .verify();
    }

    @Test
    void shouldReturnTechnologiesOfAllCapacitiesInOneRequest() {
        AtomicReference<ClientRequest> sentRequest = new AtomicReference<>();
        TechnologyAdapter technologyAdapter = createAdapter(request -> {
            sentRequest.set(request);
            return Mono.just(createJsonResponse(HttpStatus.OK, TECHNOLOGIES_BODY));
        });

        StepVerifier.create(technologyAdapter.findTechnologiesByCapacityIds(CAPACITY_IDS))
                .expectNext(aCapacityTechnologies().build())
                .expectNext(aCapacityTechnologies().withCapacityId(2L).build())
                .verifyComplete();

        assertEquals(HttpMethod.GET, sentRequest.get().method());
        assertEquals("/technologies/capacities", sentRequest.get().url().getPath());
        assertEquals("capacityIds=1,2", sentRequest.get().url().getQuery());
    }

    @ParameterizedTest
    @EnumSource(value = HttpStatus.class, names = {"BAD_REQUEST", "INTERNAL_SERVER_ERROR"})
    void shouldReturnTechnicalExceptionWhenTechnologiesCannotBeRead(HttpStatus status) {
        TechnologyAdapter technologyAdapter = createAdapter(
                request -> Mono.just(ClientResponse.create(status).build()));

        StepVerifier.create(technologyAdapter.findTechnologiesByCapacityIds(CAPACITY_IDS))
                .expectErrorSatisfies(this::assertTechnicalException)
                .verify();
    }

    @Test
    void shouldDeleteTechnologiesOfAllCapacitiesInOneRequest() {
        AtomicReference<ClientRequest> sentRequest = new AtomicReference<>();
        TechnologyAdapter technologyAdapter = createAdapter(request -> {
            sentRequest.set(request);
            return Mono.just(ClientResponse.create(HttpStatus.NO_CONTENT).build());
        });

        StepVerifier.create(technologyAdapter.deleteTechnologiesByCapacityIds(CAPACITY_IDS))
                .verifyComplete();

        assertEquals(HttpMethod.DELETE, sentRequest.get().method());
        assertEquals("/technologies/capacities", sentRequest.get().url().getPath());
        assertEquals("capacityIds=1,2", sentRequest.get().url().getQuery());
    }

    @ParameterizedTest
    @EnumSource(value = HttpStatus.class, names = {"BAD_REQUEST", "INTERNAL_SERVER_ERROR"})
    void shouldReturnTechnicalExceptionWhenTechnologiesCannotBeDeleted(HttpStatus status) {
        TechnologyAdapter technologyAdapter = createAdapter(
                request -> Mono.just(ClientResponse.create(status).build()));

        StepVerifier.create(technologyAdapter.deleteTechnologiesByCapacityIds(CAPACITY_IDS))
                .expectErrorSatisfies(this::assertTechnicalException)
                .verify();
    }

    private static Stream<Arguments> technologyErrors() {
        return Stream.of(
                arguments(HttpStatus.BAD_REQUEST, TechnicalMessage.INVALID_PARAMETERS,
                        "technologyCapacities", "Each capacity must have between 3 and 20 technologies"),
                arguments(HttpStatus.CONFLICT, TechnicalMessage.ALREADY_EXISTS,
                        "technologyId", "Technology is already associated with the capacity"));
    }

    private TechnologyAdapter createAdapter(ExchangeFunction exchangeFunction) {
        return new TechnologyAdapter(WebClient.builder().exchangeFunction(exchangeFunction).build(),
                CircuitBreaker.ofDefaults(TECHNOLOGY_INSTANCE), Bulkhead.ofDefaults(TECHNOLOGY_INSTANCE),
                Retry.of(TECHNOLOGY_INSTANCE, SINGLE_ATTEMPT), Mappers.getMapper(CapacityTechnologiesMapper.class));
    }

    private ClientResponse createErrorResponse(HttpStatus status, String param, String message) {
        return createJsonResponse(status, JSON_MAPPER.writeValueAsString(aTechnologyErrorResponse()
                .withErrors(List.of(anErrorDetail().withParam(param).withMessage(message).build()))
                .build()));
    }

    private ClientResponse createJsonResponse(HttpStatus status, String body) {
        return ClientResponse.create(status)
                .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body(body)
                .build();
    }

    private Mono<String> readBody(ClientRequest request) {
        MockClientHttpRequest httpRequest = new MockClientHttpRequest(request.method(), request.url());
        return request.writeTo(httpRequest, ExchangeStrategies.withDefaults())
                .then(Mono.defer(httpRequest::getBodyAsString));
    }

    private void assertTechnicalException(Throwable error) {
        TechnicalException exception = assertInstanceOf(TechnicalException.class, error);
        assertEquals(TechnicalMessage.INTERNAL_ERROR, exception.getTechnicalMessage());
    }
}