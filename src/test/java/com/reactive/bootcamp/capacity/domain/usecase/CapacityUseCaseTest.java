package com.reactive.bootcamp.capacity.domain.usecase;

import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.domain.spi.CapacityPersistencePort;
import com.reactive.bootcamp.capacity.domain.spi.TechnologyGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityBuilder.aCapacity;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CapacityUseCaseTest {

    private static final Long CAPACITY_ID = 1L;
    private static final List<Long> TECHNOLOGY_IDS = List.of(1L, 2L, 3L);
    private static final Capacity NEW_CAPACITY = aCapacity().withId(null).build();
    private static final Capacity SAVED_CAPACITY = aCapacity().withTechnologyIds(null).build();
    private static final Capacity REGISTERED_CAPACITY = aCapacity().build();
    private static final BusinessException TECHNOLOGY_ERROR = new BusinessException(
            TechnicalMessage.INVALID_PARAMETERS, "One or more technologies do not exist", "technologyId");

    @Mock
    private CapacityPersistencePort capacityPersistencePort;

    @Mock
    private TechnologyGateway technologyGateway;

    @InjectMocks
    private CapacityUseCase capacityUseCase;

    @Test
    void shouldReturnCapacityWithTechnologiesWhenAssociationSucceeds() {
        when(capacityPersistencePort.save(NEW_CAPACITY)).thenReturn(Mono.just(SAVED_CAPACITY));
        when(technologyGateway.associateTechnologies(CAPACITY_ID, TECHNOLOGY_IDS)).thenReturn(Mono.empty());

        StepVerifier.create(capacityUseCase.registerCapacity(NEW_CAPACITY))
                .expectNext(REGISTERED_CAPACITY)
                .verifyComplete();

        verify(capacityPersistencePort, never()).deleteById(anyLong());
    }

    @Test
    void shouldNotAssociateTechnologiesWhenNameAlreadyExists() {
        BusinessException duplicatedName = new BusinessException(
                TechnicalMessage.ALREADY_EXISTS, "Capacity name already exists", "name");
        when(capacityPersistencePort.save(NEW_CAPACITY)).thenReturn(Mono.error(duplicatedName));

        StepVerifier.create(capacityUseCase.registerCapacity(NEW_CAPACITY))
                .expectErrorMatches(error -> error == duplicatedName)
                .verify();

        verifyNoInteractions(technologyGateway);
    }

    @Test
    void shouldDeleteCapacityAndReturnTechnologyErrorWhenAssociationFails() {
        when(capacityPersistencePort.save(NEW_CAPACITY)).thenReturn(Mono.just(SAVED_CAPACITY));
        when(technologyGateway.associateTechnologies(CAPACITY_ID, TECHNOLOGY_IDS))
                .thenReturn(Mono.error(TECHNOLOGY_ERROR));
        when(capacityPersistencePort.deleteById(CAPACITY_ID)).thenReturn(Mono.empty());

        StepVerifier.create(capacityUseCase.registerCapacity(NEW_CAPACITY))
                .expectErrorMatches(error -> error == TECHNOLOGY_ERROR)
                .verify();

        verify(capacityPersistencePort).deleteById(CAPACITY_ID);
    }

    @Test
    void shouldReturnTechnologyErrorWhenDeleteAlsoFails() {
        TechnicalException deleteError = new TechnicalException(
                new IllegalStateException("Connection refused"), TechnicalMessage.INTERNAL_ERROR);
        when(capacityPersistencePort.save(NEW_CAPACITY)).thenReturn(Mono.just(SAVED_CAPACITY));
        when(technologyGateway.associateTechnologies(CAPACITY_ID, TECHNOLOGY_IDS))
                .thenReturn(Mono.error(TECHNOLOGY_ERROR));
        when(capacityPersistencePort.deleteById(CAPACITY_ID)).thenReturn(Mono.error(deleteError));

        StepVerifier.create(capacityUseCase.registerCapacity(NEW_CAPACITY))
                .expectErrorMatches(error -> error == TECHNOLOGY_ERROR)
                .verify();
    }
}