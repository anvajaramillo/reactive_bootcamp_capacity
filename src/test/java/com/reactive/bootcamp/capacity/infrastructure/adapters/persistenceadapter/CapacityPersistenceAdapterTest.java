package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter;

import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.CapacityEntity;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.mapper.CapacityEntityMapper;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.repository.CapacityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityBuilder.aCapacity;
import static com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.builder.CapacityEntityBuilder.aCapacityEntity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CapacityPersistenceAdapterTest {

    private static final Long CAPACITY_ID = 1L;
    private static final Capacity NEW_CAPACITY = aCapacity().withId(null).build();
    private static final Capacity SAVED_CAPACITY = aCapacity().withTechnologyIds(null).build();
    private static final DataAccessResourceFailureException DATABASE_ERROR =
            new DataAccessResourceFailureException("Connection refused");

    @Mock
    private CapacityRepository capacityRepository;

    @Spy
    private CapacityEntityMapper capacityEntityMapper = Mappers.getMapper(CapacityEntityMapper.class);

    @InjectMocks
    private CapacityPersistenceAdapter capacityPersistenceAdapter;

    @Test
    void shouldReturnCapacityWithGeneratedId() {
        when(capacityRepository.save(any(CapacityEntity.class)))
                .thenReturn(Mono.just(aCapacityEntity().build()));

        StepVerifier.create(capacityPersistenceAdapter.save(NEW_CAPACITY))
                .expectNext(SAVED_CAPACITY)
                .verifyComplete();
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

    private void assertTechnicalException(Throwable error) {
        TechnicalException exception = assertInstanceOf(TechnicalException.class, error);
        assertEquals(TechnicalMessage.INTERNAL_ERROR, exception.getTechnicalMessage());
        assertSame(DATABASE_ERROR, exception.getCause());
    }
}