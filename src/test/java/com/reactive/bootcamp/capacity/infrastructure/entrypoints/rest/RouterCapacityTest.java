package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest;

import com.reactive.bootcamp.capacity.domain.api.CapacityServicePort;
import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.handler.CapacityHandler;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.mapper.CapacityMapper;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Stream;

import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityBuilder.aCapacity;
import static com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.builder.CapacityRequestBuilder.aCapacityRequest;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouterCapacityTest {

    private static final String CAPACITIES_PATH = "/capacities";
    private static final String NAME_REQUIRED = "Capacity name is required";
    private static final String DESCRIPTION_REQUIRED = "Capacity description is required";
    private static final String TECHNOLOGY_IDS_REQUIRED = "Technology ids are required";
    private static final Capacity REGISTERED_CAPACITY = aCapacity().build();

    @Mock
    private CapacityServicePort capacityServicePort;

    @Spy
    private CapacityMapper capacityMapper = Mappers.getMapper(CapacityMapper.class);

    @Spy
    private RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @InjectMocks
    private CapacityHandler capacityHandler;

    @ParameterizedTest(name = "{0}")
    @MethodSource("validRequests")
    void shouldReturnCreatedWhenRequestIsValid(String scenario, CapacityRequest request) {
        when(capacityServicePort.registerCapacity(any(Capacity.class)))
                .thenReturn(Mono.just(REGISTERED_CAPACITY));

        postCapacity(request)
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.code").isEqualTo("201")
                .jsonPath("$.data.id").isEqualTo(1)
                .jsonPath("$.data.name").isEqualTo("Backend")
                .jsonPath("$.data.description").isEqualTo("Backend development")
                .jsonPath("$.data.technologyIds.length()").isEqualTo(3)
                .jsonPath("$.errors").doesNotExist();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void shouldReturnBadRequestWhenFieldIsInvalid(String scenario, CapacityRequest request,
                                                  String param, String message) {
        postCapacity(request)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("400")
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].param").isEqualTo(param)
                .jsonPath("$.errors[0].message").isEqualTo(message)
                .jsonPath("$.data").doesNotExist();

        verifyNoInteractions(capacityServicePort);
    }

    @Test
    void shouldReturnAllErrorsWhenAllFieldsAreInvalid() {
        postCapacity(aCapacityRequest().withName(null).withDescription(null).withTechnologyIds(null).build())
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(3)
                .jsonPath("$.errors[?(@.param == 'name')].message").isEqualTo(NAME_REQUIRED)
                .jsonPath("$.errors[?(@.param == 'description')].message").isEqualTo(DESCRIPTION_REQUIRED)
                .jsonPath("$.errors[?(@.param == 'technologyIds')].message").isEqualTo(TECHNOLOGY_IDS_REQUIRED);

        verifyNoInteractions(capacityServicePort);
    }

    private static Stream<Arguments> validRequests() {
        return Stream.of(
                arguments("all fields are present", aCapacityRequest().build()),
                arguments("empty technology ids are validated by technology",
                        aCapacityRequest().withTechnologyIds(List.of()).build()));
    }

    private static Stream<Arguments> invalidRequests() {
        return Stream.of(
                arguments("null name", aCapacityRequest().withName(null).build(), "name", NAME_REQUIRED),
                arguments("empty name", aCapacityRequest().withName("").build(), "name", NAME_REQUIRED),
                arguments("blank name", aCapacityRequest().withName("   ").build(), "name", NAME_REQUIRED),
                arguments("null description",
                        aCapacityRequest().withDescription(null).build(), "description", DESCRIPTION_REQUIRED),
                arguments("empty description",
                        aCapacityRequest().withDescription("").build(), "description", DESCRIPTION_REQUIRED),
                arguments("blank description",
                        aCapacityRequest().withDescription("   ").build(), "description", DESCRIPTION_REQUIRED),
                arguments("null technology ids",
                        aCapacityRequest().withTechnologyIds(null).build(),
                        "technologyIds", TECHNOLOGY_IDS_REQUIRED));
    }

    private WebTestClient.ResponseSpec postCapacity(CapacityRequest request) {
        return WebTestClient.bindToRouterFunction(new RouterCapacity().capacityRouterFunction(capacityHandler))
                .build()
                .post()
                .uri(CAPACITIES_PATH)
                .bodyValue(request)
                .exchange();
    }
}