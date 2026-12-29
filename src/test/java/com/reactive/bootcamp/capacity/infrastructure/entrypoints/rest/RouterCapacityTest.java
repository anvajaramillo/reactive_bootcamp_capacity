package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest;

import com.reactive.bootcamp.capacity.domain.api.CapacityServicePort;
import com.reactive.bootcamp.capacity.domain.enums.CapacitySortField;
import com.reactive.bootcamp.capacity.domain.enums.SortDirection;
import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.domain.model.CapacityDetail;
import com.reactive.bootcamp.capacity.domain.model.PageModel;
import com.reactive.bootcamp.capacity.domain.model.builder.PageModelBuilder;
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
import org.junit.jupiter.params.provider.ValueSource;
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
import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityDetailBuilder.aCapacityDetail;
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
    private static final PageModel<CapacityDetail> CAPACITIES_PAGE = PageModelBuilder.<CapacityDetail>aPageModel()
            .withContent(List.of(aCapacityDetail().build()))
            .build();
    private static final String INVALID_PAGE = "Page must be 0 or greater";
    private static final String SIZE_TOO_SMALL = "Size must be at least 1";
    private static final String SIZE_TOO_BIG = "Size must be at most 50";
    private static final String INVALID_SORT_BY = "Sort by must be name or technologyCount";
    private static final String INVALID_DIRECTION = "Direction must be asc or desc";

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
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.name").isEqualTo("Backend")
                .jsonPath("$.description").isEqualTo("Backend development")
                .jsonPath("$.technologyIds.length()").isEqualTo(3)
                .jsonPath("$.errors").doesNotExist();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void shouldReturnBadRequestWhenFieldIsInvalid(String scenario, CapacityRequest request,
                                                  String param, String message) {
        postCapacity(request)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].code").isEqualTo(400)
                .jsonPath("$.errors[0].param").isEqualTo(param)
                .jsonPath("$.errors[0].message").isEqualTo(message);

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

    @ParameterizedTest(name = "{0}")
    @MethodSource("validQueries")
    void shouldReturnPageWhenQueryIsValid(String query, int page, int size,
                                          CapacitySortField sortBy, SortDirection direction) {
        when(capacityServicePort.listCapacities(page, size, sortBy, direction))
                .thenReturn(Mono.just(CAPACITIES_PAGE));

        getCapacities(query)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content[0].id").isEqualTo(1)
                .jsonPath("$.content[0].name").isEqualTo("Backend")
                .jsonPath("$.content[0].description").isEqualTo("Backend development")
                .jsonPath("$.content[0].technologies[0].id").isEqualTo(1)
                .jsonPath("$.content[0].technologies[0].name").isEqualTo("Java")
                .jsonPath("$.totalElements").isEqualTo(2)
                .jsonPath("$.errors").doesNotExist();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidQueries")
    void shouldReturnBadRequestWhenQueryIsInvalid(String query, String param, String message) {
        getCapacities(query)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].code").isEqualTo(400)
                .jsonPath("$.errors[0].param").isEqualTo(param)
                .jsonPath("$.errors[0].message").isEqualTo(message);

        verifyNoInteractions(capacityServicePort);
    }

    @ParameterizedTest
    @ValueSource(strings = {"page=abc", "page=", "size=abc", "size=1.5"})
    void shouldReturnBadRequestWhenQueryIsNotANumber(String query) {
        getCapacities(query)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].code").isEqualTo(400);

        verifyNoInteractions(capacityServicePort);
    }

    @Test
    void shouldReturnAllErrorsWhenAllQueryParamsAreInvalid() {
        getCapacities("page=-1&size=0&sortBy=id&direction=up")
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(4)
                .jsonPath("$.errors[?(@.param == 'page')].message").isEqualTo(INVALID_PAGE)
                .jsonPath("$.errors[?(@.param == 'size')].message").isEqualTo(SIZE_TOO_SMALL)
                .jsonPath("$.errors[?(@.param == 'sortBy')].message").isEqualTo(INVALID_SORT_BY)
                .jsonPath("$.errors[?(@.param == 'direction')].message").isEqualTo(INVALID_DIRECTION);

        verifyNoInteractions(capacityServicePort);
    }

    private static Stream<Arguments> validQueries() {
        return Stream.of(
                arguments("", 0, 10, CapacitySortField.NAME, SortDirection.ASC),
                arguments("page=1&size=1", 1, 1, CapacitySortField.NAME, SortDirection.ASC),
                arguments("size=50", 0, 50, CapacitySortField.NAME, SortDirection.ASC),
                arguments("sortBy=name&direction=desc", 0, 10, CapacitySortField.NAME, SortDirection.DESC),
                arguments("sortBy=technologyCount&direction=asc",
                        0, 10, CapacitySortField.TECHNOLOGY_COUNT, SortDirection.ASC));
    }

    private static Stream<Arguments> invalidQueries() {
        return Stream.of(
                arguments("page=-1", "page", INVALID_PAGE),
                arguments("size=0", "size", SIZE_TOO_SMALL),
                arguments("size=51", "size", SIZE_TOO_BIG),
                arguments("sortBy=id", "sortBy", INVALID_SORT_BY),
                arguments("sortBy=", "sortBy", INVALID_SORT_BY),
                arguments("direction=up", "direction", INVALID_DIRECTION),
                arguments("direction=", "direction", INVALID_DIRECTION));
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
        return createClient()
                .post()
                .uri(CAPACITIES_PATH)
                .bodyValue(request)
                .exchange();
    }

    private WebTestClient.ResponseSpec getCapacities(String query) {
        return createClient()
                .get()
                .uri(CAPACITIES_PATH + "?" + query)
                .exchange();
    }

    private WebTestClient createClient() {
        return WebTestClient.bindToRouterFunction(new RouterCapacity().capacityRouterFunction(capacityHandler))
                .build();
    }
}