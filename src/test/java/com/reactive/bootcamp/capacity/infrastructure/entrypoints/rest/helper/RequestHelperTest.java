package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.helper;

import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.reactive.function.server.MockServerRequest;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Set;
import java.util.UUID;

import static com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder.CapacityRequestBuilder.aCapacityRequest;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RequestHelperTest {

    private static final String MESSAGE_ID = "test-001";
    private static final CapacityRequest VALID_REQUEST = aCapacityRequest().build();
    private static final CapacityRequest INVALID_REQUEST = aCapacityRequest().withName("").build();
    private static final String QUERY_PARAM = "page";
    private static final int DEFAULT_VALUE = 0;
    private static final String IDS_PARAM = "ids";
    private static final String ID_PARAM = "id";

    private final RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @Test
    void shouldReturnBodyWhenItIsValid() {
        MockServerRequest request = MockServerRequest.builder().body(Mono.just(VALID_REQUEST));

        StepVerifier.create(requestHelper.getValidBody(request, CapacityRequest.class))
                .expectNext(VALID_REQUEST)
                .verifyComplete();
    }

    @Test
    void shouldReturnValidationErrorWhenBodyIsInvalid() {
        MockServerRequest request = MockServerRequest.builder().body(Mono.just(INVALID_REQUEST));

        StepVerifier.create(requestHelper.getValidBody(request, CapacityRequest.class))
                .expectError(ConstraintViolationException.class)
                .verify();
    }

    @Test
    void shouldReturnInputErrorWhenBodyIsMissing() {
        MockServerRequest request = MockServerRequest.builder().body(Mono.empty());

        StepVerifier.create(requestHelper.getValidBody(request, CapacityRequest.class))
                .expectErrorSatisfies(error -> {
                    ServerWebInputException exception = assertInstanceOf(ServerWebInputException.class, error);
                    assertEquals("Request body is required", exception.getReason());
                })
                .verify();
    }

    @Test
    void shouldAcceptValidBody() {
        assertDoesNotThrow(() -> requestHelper.validate(VALID_REQUEST));
    }

    @Test
    void shouldThrowExceptionWithViolationsWhenBodyIsInvalid() {
        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class, () -> requestHelper.validate(INVALID_REQUEST));

        assertEquals(1, exception.getConstraintViolations().size());
        ConstraintViolation<?> violation = exception.getConstraintViolations().iterator().next();
        assertEquals("name", violation.getPropertyPath().toString());
        assertEquals("Capacity name is required", violation.getMessage());
    }

    @Test
    void shouldReturnMessageIdFromHeader() {
        MockServerRequest request = MockServerRequest.builder().header("x-message-id", MESSAGE_ID).build();

        assertEquals(MESSAGE_ID, requestHelper.getMessageId(request));
    }

    @Test
    void shouldGenerateMessageIdWhenHeaderIsMissing() {
        MockServerRequest request = MockServerRequest.builder().build();

        String messageId = requestHelper.getMessageId(request);

        assertDoesNotThrow(() -> UUID.fromString(messageId));
    }

    @Test
    void shouldReturnQueryParamAsNumber() {
        MockServerRequest request = MockServerRequest.builder().queryParam(QUERY_PARAM, "2").build();

        assertEquals(2, requestHelper.getQueryInt(request, QUERY_PARAM, DEFAULT_VALUE));
    }

    @Test
    void shouldReturnDefaultValueWhenQueryParamIsMissing() {
        MockServerRequest request = MockServerRequest.builder().build();

        assertEquals(DEFAULT_VALUE, requestHelper.getQueryInt(request, QUERY_PARAM, DEFAULT_VALUE));
    }

    @Test
    void shouldThrowExceptionWhenQueryParamIsNotANumber() {
        MockServerRequest request = MockServerRequest.builder().queryParam(QUERY_PARAM, "abc").build();

        ServerWebInputException exception = assertThrows(ServerWebInputException.class,
                () -> requestHelper.getQueryInt(request, QUERY_PARAM, DEFAULT_VALUE));

        assertEquals("page must be a number", exception.getReason());
    }

    @Test
    void shouldReturnQueryParamAsIds() {
        MockServerRequest request = MockServerRequest.builder().queryParam(IDS_PARAM, "1,2").build();

        assertEquals(Set.of(1L, 2L), requestHelper.getQueryIds(request, IDS_PARAM));
    }

    @Test
    void shouldReturnNoIdsWhenQueryParamIsMissing() {
        MockServerRequest request = MockServerRequest.builder().build();

        assertEquals(Set.of(), requestHelper.getQueryIds(request, IDS_PARAM));
    }

    @Test
    void shouldReturnPathParamAsId() {
        MockServerRequest request = MockServerRequest.builder().pathVariable(ID_PARAM, "1").build();

        assertEquals(1L, requestHelper.getPathId(request, ID_PARAM));
    }
}