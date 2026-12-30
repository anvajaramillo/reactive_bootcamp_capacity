package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology;

import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.mapper.CapacityTechnologiesMapper;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadConfig;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import tools.jackson.databind.json.JsonMapper;

import java.net.ConnectException;
import java.net.URI;
import java.time.Duration;
import java.util.List;

import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityTechnologiesBuilder.aCapacityTechnologies;
import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.config.TechnologyResilienceConfig.TECHNOLOGY_INSTANCE;
import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder.CapacityTechnologiesResponseBuilder.aCapacityTechnologiesResponse;
import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder.TechnologyErrorResponseBuilder.aTechnologyErrorResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyAdapterResilienceTest {

    private static final JsonMapper JSON_MAPPER = new JsonMapper();
    private static final Long CAPACITY_ID = 1L;
    private static final List<Long> TECHNOLOGY_IDS = List.of(4L, 6L, 7L);
    private static final int MAX_CONCURRENT_CALLS = 1;
    private static final BulkheadConfig BULKHEAD_CONFIG = BulkheadConfig.custom()
            .maxConcurrentCalls(MAX_CONCURRENT_CALLS)
            .build();
    private static final int MINIMUM_CALLS = 5;
    private static final CircuitBreakerConfig CIRCUIT_BREAKER_CONFIG = CircuitBreakerConfig.custom()
            .minimumNumberOfCalls(MINIMUM_CALLS)
            .ignoreExceptions(BusinessException.class)
            .build();
    private static final int MAX_ATTEMPTS = 3;
    private static final RetryConfig RETRY_CONFIG = RetryConfig.custom()
            .maxAttempts(MAX_ATTEMPTS)
            .waitDuration(Duration.ofMillis(1))
            .retryExceptions(WebClientRequestException.class)
            .build();
    private static final WebClientRequestException CONNECTION_ERROR = new WebClientRequestException(
            new ConnectException("Connection refused"), HttpMethod.GET,
            URI.create("/technologies/capacities"), HttpHeaders.EMPTY);
    private static final List<Long> CAPACITY_IDS = List.of(CAPACITY_ID);
    private static final String TECHNOLOGIES_BODY = JSON_MAPPER.writeValueAsString(
            List.of(aCapacityTechnologiesResponse().build()));
    private static final String ERROR_BODY = JSON_MAPPER.writeValueAsString(aTechnologyErrorResponse().build());

    @Mock
    private ExchangeFunction exchangeFunction;

    private CircuitBreaker circuitBreaker;
    private Bulkhead bulkhead;
    private TechnologyAdapter technologyAdapter;

    @BeforeEach
    void setUp() {
        circuitBreaker = CircuitBreaker.of(TECHNOLOGY_INSTANCE, CIRCUIT_BREAKER_CONFIG);
        bulkhead = Bulkhead.of(TECHNOLOGY_INSTANCE, BULKHEAD_CONFIG);
        technologyAdapter = new TechnologyAdapter(
                WebClient.builder().exchangeFunction(exchangeFunction).build(), circuitBreaker, bulkhead,
                Retry.of(TECHNOLOGY_INSTANCE, RETRY_CONFIG), Mappers.getMapper(CapacityTechnologiesMapper.class));
    }

    @Test
    void shouldRecordSuccessAndReleaseBulkheadWhenTechnologyResponds() {
        mockTechnologyResponse(HttpStatus.CREATED);

        StepVerifier.create(technologyAdapter.associateTechnologies(CAPACITY_ID, TECHNOLOGY_IDS))
                .verifyComplete();

        assertEquals(1, circuitBreaker.getMetrics().getNumberOfSuccessfulCalls());
        assertBulkheadIsReleased();
    }

    @Test
    void shouldRecordFailureAndReleaseBulkheadWhenTechnologyFails() {
        mockTechnologyResponse(HttpStatus.INTERNAL_SERVER_ERROR);

        assertCallsFail(1, TechnicalException.class);

        assertEquals(1, circuitBreaker.getMetrics().getNumberOfFailedCalls());
        assertBulkheadIsReleased();
    }

    @ParameterizedTest
    @EnumSource(value = HttpStatus.class, names = {"BAD_REQUEST", "CONFLICT"})
    void shouldKeepCircuitBreakerClosedWhenTechnologyReturnsBusinessErrors(HttpStatus status) {
        mockTechnologyResponse(status);

        assertCallsFail(MINIMUM_CALLS + 1, BusinessException.class);

        assertEquals(CircuitBreaker.State.CLOSED, circuitBreaker.getState());
        verify(exchangeFunction, times(MINIMUM_CALLS + 1)).exchange(any());
    }

    @Test
    void shouldOpenCircuitBreakerWhenTechnologyKeepsFailing() {
        mockTechnologyResponse(HttpStatus.INTERNAL_SERVER_ERROR);

        assertCallsFail(MINIMUM_CALLS + 1, TechnicalException.class);

        assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());
        verify(exchangeFunction, times(MINIMUM_CALLS)).exchange(any());
    }

    @Test
    void shouldNotCallTechnologyWhenCircuitBreakerIsOpen() {
        circuitBreaker.transitionToOpenState();

        assertCallIsRejected(CallNotPermittedException.class);

        assertBulkheadIsReleased();
    }

    @Test
    void shouldNotCallTechnologyWhenBulkheadIsFull() {
        bulkhead.acquirePermission();

        assertCallIsRejected(BulkheadFullException.class);

        assertEquals(0, circuitBreaker.getMetrics().getNumberOfFailedCalls());
    }

    @Test
    void shouldRetryUntilTechnologyIsAvailable() {
        when(exchangeFunction.exchange(any()))
                .thenReturn(Mono.error(CONNECTION_ERROR), Mono.error(CONNECTION_ERROR),
                        Mono.just(createResponse(HttpStatus.OK, TECHNOLOGIES_BODY)));

        StepVerifier.create(technologyAdapter.findTechnologiesByCapacityIds(CAPACITY_IDS))
                .expectNext(aCapacityTechnologies().build())
                .verifyComplete();

        verify(exchangeFunction, times(MAX_ATTEMPTS)).exchange(any());
    }

    @Test
    void shouldStopRetryingAfterMaxAttempts() {
        when(exchangeFunction.exchange(any())).thenReturn(Mono.error(CONNECTION_ERROR));

        assertTechnologiesCannotBeRead(WebClientRequestException.class);

        assertEquals(MAX_ATTEMPTS, circuitBreaker.getMetrics().getNumberOfFailedCalls());
        verify(exchangeFunction, times(MAX_ATTEMPTS)).exchange(any());
    }

    @Test
    void shouldNotRetryWhenTechnologyRespondsWithError() {
        mockTechnologyResponse(HttpStatus.INTERNAL_SERVER_ERROR);

        assertTechnologiesCannotBeRead(WebClientResponseException.InternalServerError.class);

        verify(exchangeFunction, times(1)).exchange(any());
    }

    @Test
    void shouldNotRetryWhenCircuitBreakerIsOpen() {
        circuitBreaker.transitionToOpenState();

        assertTechnologiesCannotBeRead(CallNotPermittedException.class);

        verifyNoInteractions(exchangeFunction);
    }

    @Test
    void shouldNotRetryWhenAssociatingTechnologies() {
        when(exchangeFunction.exchange(any())).thenReturn(Mono.error(CONNECTION_ERROR));

        assertCallsFail(1, TechnicalException.class);

        verify(exchangeFunction, times(1)).exchange(any());
    }

    @Test
    void shouldRetryDeletionUntilTechnologyIsAvailable() {
        when(exchangeFunction.exchange(any()))
                .thenReturn(Mono.error(CONNECTION_ERROR), Mono.error(CONNECTION_ERROR),
                        Mono.just(ClientResponse.create(HttpStatus.NO_CONTENT).build()));

        StepVerifier.create(technologyAdapter.deleteTechnologiesByCapacityIds(CAPACITY_IDS))
                .verifyComplete();

        verify(exchangeFunction, times(MAX_ATTEMPTS)).exchange(any());
        assertBulkheadIsReleased();
    }

    @Test
    void shouldStopRetryingDeletionAfterMaxAttempts() {
        when(exchangeFunction.exchange(any())).thenReturn(Mono.error(CONNECTION_ERROR));

        assertTechnologiesCannotBeDeleted(WebClientRequestException.class);

        assertEquals(MAX_ATTEMPTS, circuitBreaker.getMetrics().getNumberOfFailedCalls());
        verify(exchangeFunction, times(MAX_ATTEMPTS)).exchange(any());
    }

    @Test
    void shouldNotRetryDeletionWhenTechnologyRespondsWithError() {
        mockTechnologyResponse(HttpStatus.INTERNAL_SERVER_ERROR);

        assertTechnologiesCannotBeDeleted(WebClientResponseException.InternalServerError.class);

        verify(exchangeFunction, times(1)).exchange(any());
    }

    @Test
    void shouldNotDeleteTechnologiesWhenCircuitBreakerIsOpen() {
        circuitBreaker.transitionToOpenState();

        assertTechnologiesCannotBeDeleted(CallNotPermittedException.class);

        verifyNoInteractions(exchangeFunction);
    }

    @Test
    void shouldNotDeleteTechnologiesWhenBulkheadIsFull() {
        bulkhead.acquirePermission();

        assertTechnologiesCannotBeDeleted(BulkheadFullException.class);

        verifyNoInteractions(exchangeFunction);
    }

    private void mockTechnologyResponse(HttpStatus status) {
        when(exchangeFunction.exchange(any()))
                .thenAnswer(invocation -> Mono.just(createResponse(status, ERROR_BODY)));
    }

    private ClientResponse createResponse(HttpStatus status, String body) {
        return ClientResponse.create(status)
                .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body(body)
                .build();
    }

    private void assertTechnologiesCannotBeRead(Class<? extends Throwable> expectedCause) {
        StepVerifier.create(technologyAdapter.findTechnologiesByCapacityIds(CAPACITY_IDS))
                .expectErrorSatisfies(error -> assertTechnicalException(error, expectedCause))
                .verify();
    }

    private void assertTechnicalException(Throwable error, Class<? extends Throwable> expectedCause) {
        assertInstanceOf(TechnicalException.class, error);
        assertInstanceOf(expectedCause, error.getCause());
    }

    private void assertCallsFail(int calls, Class<? extends Throwable> expectedError) {
        for (int call = 0; call < calls; call++) {
            StepVerifier.create(technologyAdapter.associateTechnologies(CAPACITY_ID, TECHNOLOGY_IDS))
                    .expectError(expectedError)
                    .verify();
        }
    }

    private void assertCallIsRejected(Class<? extends Throwable> expectedCause) {
        StepVerifier.create(technologyAdapter.associateTechnologies(CAPACITY_ID, TECHNOLOGY_IDS))
                .expectErrorSatisfies(error -> assertTechnicalException(error, expectedCause))
                .verify();

        verifyNoInteractions(exchangeFunction);
    }

    private void assertBulkheadIsReleased() {
        assertEquals(MAX_CONCURRENT_CALLS, bulkhead.getMetrics().getAvailableConcurrentCalls());
    }

    private void assertTechnologiesCannotBeDeleted(Class<? extends Throwable> expectedCause) {
        StepVerifier.create(technologyAdapter.deleteTechnologiesByCapacityIds(CAPACITY_IDS))
                .expectErrorSatisfies(error -> assertTechnicalException(error, expectedCause))
                .verify();
    }
}