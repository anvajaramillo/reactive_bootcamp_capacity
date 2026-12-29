package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter;

import com.reactive.bootcamp.capacity.domain.enums.CapacitySortField;
import com.reactive.bootcamp.capacity.domain.enums.SortDirection;
import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.domain.model.PageModel;
import com.reactive.bootcamp.capacity.domain.model.builder.PageModelBuilder;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.CapacityEntity;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.mapper.CapacityEntityMapper;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.repository.CapacityRepository;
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
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery.ReactiveFluentQuery;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityBuilder.aCapacity;
import static com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.builder.CapacityEntityBuilder.aCapacityEntity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.assertArg;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CapacityPersistenceAdapterTest {

    private static final Long CAPACITY_ID = 1L;
    private static final Capacity NEW_CAPACITY = aCapacity().withId(null).build();
    private static final Capacity SAVED_CAPACITY = aCapacity().withTechnologyIds(null).build();
    private static final CapacityEntity CAPACITY_ENTITY = aCapacityEntity().build();
    private static final DataAccessResourceFailureException DATABASE_ERROR =
            new DataAccessResourceFailureException("Connection refused");
    private static final int PAGE = 1;
    private static final int SIZE = 10;
    private static final long TOTAL_ELEMENTS = 11;
    private static final PageModel<Capacity> CAPACITIES_PAGE = PageModelBuilder.<Capacity>aPageModel()
            .withContent(List.of(SAVED_CAPACITY))
            .withPage(PAGE)
            .withSize(SIZE)
            .withTotalElements(TOTAL_ELEMENTS)
            .build();
    private static final Set<Long> CAPACITY_IDS = Set.of(CAPACITY_ID);

    @Mock
    private CapacityRepository capacityRepository;

    @Mock
    private ReactiveFluentQuery<CapacityEntity> fluentQuery;

    @Spy
    private CapacityEntityMapper capacityEntityMapper = Mappers.getMapper(CapacityEntityMapper.class);

    @InjectMocks
    private CapacityPersistenceAdapter capacityPersistenceAdapter;

    @Test
    void shouldReturnCapacityWithGeneratedId() {
        when(capacityRepository.save(any(CapacityEntity.class)))
                .thenReturn(Mono.just(CAPACITY_ENTITY));

        StepVerifier.create(capacityPersistenceAdapter.save(NEW_CAPACITY))
                .expectNext(SAVED_CAPACITY)
                .verifyComplete();
    }

    @Test
    void shouldSaveTechnologyCount() {
        when(capacityRepository.save(any(CapacityEntity.class)))
                .thenReturn(Mono.just(CAPACITY_ENTITY));

        StepVerifier.create(capacityPersistenceAdapter.save(NEW_CAPACITY))
                .expectNextCount(1)
                .verifyComplete();

        verify(capacityRepository).save(assertArg(entity -> assertEquals(
                NEW_CAPACITY.technologyIds().size(), entity.getTechnologyCount())));
    }

    @Test
    void shouldReturnBusinessExceptionWhenNameIsDuplicated() {
        when(capacityRepository.save(any(CapacityEntity.class)))
                .thenReturn(Mono.error(new DuplicateKeyException("capacity_unique")));

        StepVerifier.create(capacityPersistenceAdapter.save(NEW_CAPACITY))
                .expectErrorSatisfies(error -> {
                    BusinessException exception = assertInstanceOf(BusinessException.class, error);
                    assertEquals(TechnicalMessage.ALREADY_EXISTS, exception.getTechnicalMessage());
                    assertEquals("Capacity name already exists", exception.getMessage());
                    assertEquals("name", exception.getParam());
                })
                .verify();
    }

    @Test
    void shouldReturnTechnicalExceptionWhenSaveFails() {
        when(capacityRepository.save(any(CapacityEntity.class))).thenReturn(Mono.error(DATABASE_ERROR));

        StepVerifier.create(capacityPersistenceAdapter.save(NEW_CAPACITY))
                .expectErrorSatisfies(this::assertTechnicalException)
                .verify();
    }

    @Test
    void shouldCompleteWhenCapacityIsDeleted() {
        when(capacityRepository.deleteById(CAPACITY_ID)).thenReturn(Mono.empty());

        StepVerifier.create(capacityPersistenceAdapter.deleteById(CAPACITY_ID))
                .verifyComplete();
    }

    @Test
    void shouldReturnTechnicalExceptionWhenDeleteFails() {
        when(capacityRepository.deleteById(CAPACITY_ID)).thenReturn(Mono.error(DATABASE_ERROR));

        StepVerifier.create(capacityPersistenceAdapter.deleteById(CAPACITY_ID))
                .expectErrorSatisfies(this::assertTechnicalException)
                .verify();
    }

    @ParameterizedTest
    @MethodSource("sortOptions")
    void shouldReturnRequestedPageSorted(CapacitySortField sortBy, SortDirection direction, Sort expectedSort) {
        PageRequest pageRequest = PageRequest.of(PAGE, SIZE, expectedSort);
        mockFindBy();
        when(fluentQuery.page(pageRequest)).thenReturn(Mono.just(
                new PageImpl<>(List.of(CAPACITY_ENTITY), pageRequest, TOTAL_ELEMENTS)));

        StepVerifier.create(capacityPersistenceAdapter.findPage(PAGE, SIZE, sortBy, direction))
                .expectNext(CAPACITIES_PAGE)
                .verifyComplete();
    }

    @Test
    void shouldReturnTechnicalExceptionWhenFindPageFails() {
        mockFindBy();
        when(fluentQuery.page(any())).thenReturn(Mono.error(DATABASE_ERROR));

        StepVerifier.create(capacityPersistenceAdapter.findPage(
                        PAGE, SIZE, CapacitySortField.NAME, SortDirection.ASC))
                .expectErrorSatisfies(this::assertTechnicalException)
                .verify();
    }

    @Test
    void shouldReturnNumberOfExistingCapacities() {
        when(capacityRepository.countByIdIn(CAPACITY_IDS)).thenReturn(Mono.just(1L));

        StepVerifier.create(capacityPersistenceAdapter.countByIds(CAPACITY_IDS))
                .expectNext(1L)
                .verifyComplete();
    }

    @Test
    void shouldReturnTechnicalExceptionWhenCountFails() {
        when(capacityRepository.countByIdIn(CAPACITY_IDS)).thenReturn(Mono.error(DATABASE_ERROR));

        StepVerifier.create(capacityPersistenceAdapter.countByIds(CAPACITY_IDS))
                .expectErrorSatisfies(this::assertTechnicalException)
                .verify();
    }

    private static Stream<Arguments> sortOptions() {
        return Stream.of(
                arguments(CapacitySortField.NAME, SortDirection.ASC,
                        Sort.by(Sort.Order.asc("name"), Sort.Order.asc("id"))),
                arguments(CapacitySortField.NAME, SortDirection.DESC,
                        Sort.by(Sort.Order.desc("name"), Sort.Order.asc("id"))),
                arguments(CapacitySortField.TECHNOLOGY_COUNT, SortDirection.ASC,
                        Sort.by(Sort.Order.asc("technologyCount"), Sort.Order.asc("id"))),
                arguments(CapacitySortField.TECHNOLOGY_COUNT, SortDirection.DESC,
                        Sort.by(Sort.Order.desc("technologyCount"), Sort.Order.asc("id"))));
    }

    private void mockFindBy() {
        when(capacityRepository.findBy(any(), any())).thenAnswer(invocation -> {
            Function<ReactiveFluentQuery<CapacityEntity>, Object> query = invocation.getArgument(1);
            return query.apply(fluentQuery);
        });
    }

    private void assertTechnicalException(Throwable error) {
        TechnicalException exception = assertInstanceOf(TechnicalException.class, error);
        assertEquals(TechnicalMessage.INTERNAL_ERROR, exception.getTechnicalMessage());
        assertSame(DATABASE_ERROR, exception.getCause());
    }
}