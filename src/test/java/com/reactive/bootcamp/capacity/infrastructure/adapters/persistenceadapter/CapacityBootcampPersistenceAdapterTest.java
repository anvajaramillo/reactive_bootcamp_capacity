package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter;

import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.CapacityBootcampEntity;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.mapper.CapacityBootcampEntityMapper;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.repository.CapacityBootcampRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Set;

import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityBootcampBuilder.aCapacityBootcamp;
import static com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.builder.CapacityBootcampEntityBuilder.aCapacityBootcampEntity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CapacityBootcampPersistenceAdapterTest {

    private static final Long OTHER_ID = 2L;
    private static final List<CapacityBootcamp> NEW_RELATIONS = List.of(
            aCapacityBootcamp().withId(null).build(),
            aCapacityBootcamp().withId(null).withCapacityId(OTHER_ID).build());
    private static final List<CapacityBootcampEntity> SAVED_ENTITIES = List.of(
            aCapacityBootcampEntity().build(),
            aCapacityBootcampEntity().withId(OTHER_ID).withCapacityId(OTHER_ID).build());
    private static final List<CapacityBootcamp> SAVED_RELATIONS = List.of(
            aCapacityBootcamp().build(),
            aCapacityBootcamp().withId(OTHER_ID).withCapacityId(OTHER_ID).build());
    private static final DataAccessResourceFailureException DATABASE_ERROR =
            new DataAccessResourceFailureException("Connection refused");
    private static final Set<Long> BOOTCAMP_IDS = Set.of(1L);
    private static final CapacityBootcampEntity FOUND_ENTITY = aCapacityBootcampEntity()
            .withCapacityName("Backend")
            .withCapacityDescription("Backend development")
            .build();
    private static final CapacityBootcamp FOUND_RELATION = aCapacityBootcamp()
            .withCapacityName("Backend")
            .withCapacityDescription("Backend development")
            .build();

    @Mock
    private CapacityBootcampRepository capacityBootcampRepository;

    @Spy
    private CapacityBootcampEntityMapper capacityBootcampEntityMapper =
            Mappers.getMapper(CapacityBootcampEntityMapper.class);

    @InjectMocks
    private CapacityBootcampPersistenceAdapter capacityBootcampPersistenceAdapter;

    @Test
    void shouldReturnRelationsWithGeneratedIds() {
        when(capacityBootcampRepository.saveAll(anyList())).thenReturn(Flux.fromIterable(SAVED_ENTITIES));

        StepVerifier.create(capacityBootcampPersistenceAdapter.saveAll(NEW_RELATIONS))
                .expectNextSequence(SAVED_RELATIONS)
                .verifyComplete();
    }

    @Test
    void shouldReturnBusinessExceptionWhenRelationAlreadyExists() {
        when(capacityBootcampRepository.saveAll(anyList()))
                .thenReturn(Flux.error(new DuplicateKeyException("capacity_bootcamp_unique")));

        StepVerifier.create(capacityBootcampPersistenceAdapter.saveAll(NEW_RELATIONS))
                .expectErrorSatisfies(error -> {
                    BusinessException exception = assertInstanceOf(BusinessException.class, error);
                    assertEquals(TechnicalMessage.ALREADY_EXISTS, exception.getTechnicalMessage());
                    assertEquals("Capacity is already associated with the bootcamp", exception.getMessage());
                    assertEquals("capacityId", exception.getParam());
                })
                .verify();
    }

    @Test
    void shouldReturnTechnicalExceptionWhenSaveFails() {
        when(capacityBootcampRepository.saveAll(anyList())).thenReturn(Flux.error(DATABASE_ERROR));

        StepVerifier.create(capacityBootcampPersistenceAdapter.saveAll(NEW_RELATIONS))
                .expectErrorSatisfies(this::assertTechnicalError)
                .verify();
    }

    @Test
    void shouldReturnCapacitiesWithNameAndDescription() {
        when(capacityBootcampRepository.findCapacitiesByBootcampIds(BOOTCAMP_IDS))
                .thenReturn(Flux.just(FOUND_ENTITY));

        StepVerifier.create(capacityBootcampPersistenceAdapter.findCapacitiesByBootcampIds(BOOTCAMP_IDS))
                .expectNext(FOUND_RELATION)
                .verifyComplete();
    }

    @Test
    void shouldReturnTechnicalExceptionWhenFindFails() {
        when(capacityBootcampRepository.findCapacitiesByBootcampIds(BOOTCAMP_IDS))
                .thenReturn(Flux.error(DATABASE_ERROR));

        StepVerifier.create(capacityBootcampPersistenceAdapter.findCapacitiesByBootcampIds(BOOTCAMP_IDS))
                .expectErrorSatisfies(this::assertTechnicalError)
                .verify();
    }

    private void assertTechnicalError(Throwable error) {
        TechnicalException exception = assertInstanceOf(TechnicalException.class, error);
        assertEquals(TechnicalMessage.INTERNAL_ERROR, exception.getTechnicalMessage());
        assertSame(DATABASE_ERROR, exception.getCause());
    }


}