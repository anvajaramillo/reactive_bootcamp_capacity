package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology;

import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadConfig;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.config.TechnologyResilienceConfig.TECHNOLOGY_INSTANCE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyAdapterResilienceTest {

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
    private static final String ERROR_BODY = "{\"errors\":[{\"param\":\"technologyId\",\"message\":\"error\"}]}";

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
                WebClient.builder().exchangeFunction(exchangeFunction).build(), circuitBreaker, bulkhead);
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

    private void mockTechnologyResponse(HttpStatus status) {
        when(exchangeFunction.exchange(any())).thenAnswer(invocation -> Mono.just(ClientResponse.create(status)
                .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body(ERROR_BODY)
                .build()));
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
                .expectErrorSatisfies(error -> {
                    assertInstanceOf(TechnicalException.class, error);
                    assertInstanceOf(expectedCause, error.getCause());
                })
                .verify();

        verifyNoInteractions(exchangeFunction);
    }

    private void assertBulkheadIsReleased() {
        assertEquals(MAX_CONCURRENT_CALLS, bulkhead.getMetrics().getAvailableConcurrentCalls());
    }
}