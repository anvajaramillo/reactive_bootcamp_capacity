package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest;

import com.reactive.bootcamp.capacity.domain.api.CapacityBootcampServicePort;
import com.reactive.bootcamp.capacity.domain.model.BootcampCapacities;
import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.RouterCapacityBootcamp;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampsRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.handler.CapacityBootcampHandler;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.mapper.CapacityBootcampMapper;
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
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static com.reactive.bootcamp.capacity.domain.model.builder.BootcampCapacitiesBuilder.aBootcampCapacities;
import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityBootcampBuilder.aCapacityBootcamp;
import static com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder.CapacityBootcampRequestBuilder.aCapacityBootcampRequest;
import static com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder.CapacityBootcampsRequestBuilder.aCapacityBootcampsRequest;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouterCapacityBootcampTest {

    private static final String CAPACITY_BOOTCAMPS_PATH = "/capacities/bootcamps";
    private static final String CAPACITY_ID_REQUIRED = "Capacity id is required";
    private static final String BOOTCAMP_ID_REQUIRED = "Bootcamp id is required";
    private static final CapacityBootcampRequest VALID_RELATION = aCapacityBootcampRequest().build();
    private static final CapacityBootcamp SAVED_RELATION = aCapacityBootcamp().build();
    private static final BootcampCapacities BOOTCAMP_CAPACITIES = aBootcampCapacities().build();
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

    @ParameterizedTest(name = "{0}")
    @MethodSource("validRequests")
    void shouldReturnCreatedWhenRequestIsValid(String scenario, List<CapacityBootcampRequest> relations) {
        when(capacityBootcampServicePort.registerCapacityBootcamps(anyList()))
                .thenReturn(Flux.just(SAVED_RELATION));

        postRelations(relations)
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].id").isEqualTo(1)
                .jsonPath("$[0].capacityId").isEqualTo(1)
                .jsonPath("$[0].bootcampId").isEqualTo(1);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void shouldReturnBadRequestWhenRequestIsInvalid(String scenario, List<CapacityBootcampRequest> relations,
                                                    String param, String message) {
        postRelations(relations)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].code").isEqualTo(400)
                .jsonPath("$.errors[0].param").isEqualTo(param)
                .jsonPath("$.errors[0].message").isEqualTo(message);

        verifyNoInteractions(capacityBootcampServicePort);
    }

    @Test
    void shouldReturnAllErrorsWhenAllFieldsAreInvalid() {
        postRelations(List.of(aCapacityBootcampRequest().withCapacityId(null).withBootcampId(null).build()))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(2)
                .jsonPath("$.errors[?(@.param == 'capacityBootcamps[0].capacityId')].message")
                .isEqualTo(CAPACITY_ID_REQUIRED)
                .jsonPath("$.errors[?(@.param == 'capacityBootcamps[0].bootcampId')].message")
                .isEqualTo(BOOTCAMP_ID_REQUIRED);

        verifyNoInteractions(capacityBootcampServicePort);
    }

    @ParameterizedTest
    @ValueSource(strings = {"?bootcampIds=1", "?bootcampIds=1,2", "?bootcampIds=1,1"})
    void shouldReturnCapacitiesWhenBootcampIdsAreValid(String query) {
        when(capacityBootcampServicePort.findCapacitiesByBootcampIds(anySet()))
                .thenReturn(Flux.just(BOOTCAMP_CAPACITIES));

        getCapacities(query)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].bootcampId").isEqualTo(1)
                .jsonPath("$[0].capacities.length()").isEqualTo(1)
                .jsonPath("$[0].capacities[0].id").isEqualTo(1)
                .jsonPath("$[0].capacities[0].name").isEqualTo("Backend")
                .jsonPath("$[0].capacities[0].description").doesNotExist()
                .jsonPath("$[0].capacities[0].technologies[0].id").isEqualTo(1)
                .jsonPath("$[0].capacities[0].technologies[0].name").isEqualTo("Java");
    }

    @Test
    void shouldReturnBadRequestWhenBootcampIdsAreMissing() {
        getCapacities("")
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].code").isEqualTo(400)
                .jsonPath("$.errors[0].param").isEqualTo("bootcampIds")
                .jsonPath("$.errors[0].message").isEqualTo("Bootcamp ids are required");

        verifyNoInteractions(capacityBootcampServicePort);
    }

    @ParameterizedTest
    @ValueSource(strings = {"?bootcampIds=", "?bootcampIds=abc", "?bootcampIds=1,a", "?bootcampIds=1.5"})
    void shouldReturnBadRequestWhenBootcampIdsAreNotNumbers(String query) {
        getCapacities(query)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].code").isEqualTo(400)
                .jsonPath("$.errors[0].message")
                .isEqualTo("400 BAD_REQUEST \"Ids must be numbers separated by commas\"");

        verifyNoInteractions(capacityBootcampServicePort);
    }

    @Test
    void shouldReturnNoContentWhenBootcampIdIsValid() {
        when(capacityBootcampServicePort.deleteCapacitiesByBootcampId(BOOTCAMP_ID)).thenReturn(Mono.empty());

        deleteCapacities("1")
                .expectStatus().isNoContent()
                .expectHeader().exists("x-message-id")
                .expectBody().isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "1.5", "1,2"})
    void shouldReturnBadRequestWhenBootcampIdIsNotANumber(String bootcampId) {
        deleteCapacities(bootcampId)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].code").isEqualTo(400)
                .jsonPath("$.errors[0].message")
                .isEqualTo("400 BAD_REQUEST \"bootcampId must be a number\"");

        verifyNoInteractions(capacityBootcampServicePort);
    }

    private static Stream<Arguments> validRequests() {
        return Stream.of(
                arguments("all fields are present", List.of(VALID_RELATION)),
                arguments("empty list is validated by the use case", List.of()));
    }

    private static Stream<Arguments> invalidRequests() {
        return Stream.of(
                arguments("null list", null, "capacityBootcamps", "Capacity bootcamps are required"),
                arguments("null relation", Collections.singletonList(null),
                        "capacityBootcamps[0].<list element>", "Capacity bootcamp must not be null"),
                arguments("null capacity id", List.of(aCapacityBootcampRequest().withCapacityId(null).build()),
                        "capacityBootcamps[0].capacityId", CAPACITY_ID_REQUIRED),
                arguments("null bootcamp id in second relation",
                        List.of(VALID_RELATION, aCapacityBootcampRequest().withBootcampId(null).build()),
                        "capacityBootcamps[1].bootcampId", BOOTCAMP_ID_REQUIRED));
    }

    private WebTestClient.ResponseSpec postRelations(List<CapacityBootcampRequest> relations) {
        CapacityBootcampsRequest request = aCapacityBootcampsRequest().withCapacityBootcamps(relations).build();

        return createClient()
                .post()
                .uri(CAPACITY_BOOTCAMPS_PATH)
                .bodyValue(request)
                .exchange();
    }

    private WebTestClient.ResponseSpec getCapacities(String query) {
        return createClient()
                .get()
                .uri(CAPACITY_BOOTCAMPS_PATH + query)
                .exchange();
    }

    private WebTestClient createClient() {
        return WebTestClient.bindToRouterFunction(
                        new RouterCapacityBootcamp().capacityBootcampRouterFunction(capacityBootcampHandler))
                .build();
    }

    private WebTestClient.ResponseSpec deleteCapacities(String bootcampId) {
        return createClient()
                .delete()
                .uri(CAPACITY_BOOTCAMPS_PATH + "/" + bootcampId)
                .exchange();
    }
}