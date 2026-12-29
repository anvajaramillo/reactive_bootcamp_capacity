package com.reactive.bootcamp.capacity.domain.usecase;

import com.reactive.bootcamp.capacity.domain.api.CapacityServicePort;
import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import com.reactive.bootcamp.capacity.domain.spi.CapacityBootcampPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityBootcampBuilder.aCapacityBootcamp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CapacityBootcampUseCaseTest {

    private static final Long BOOTCAMP_ID = 1L;
    private static final Long OTHER_BOOTCAMP_ID = 2L;
    private static final Set<Long> CAPACITY_IDS = Set.of(1L, 2L);
    private static final List<CapacityBootcamp> NEW_RELATIONS = createRelations(BOOTCAMP_ID, 1L, 2L);
    private static final List<CapacityBootcamp> SAVED_RELATIONS = List.of(
            aCapacityBootcamp().build(),
            aCapacityBootcamp().withId(2L).withCapacityId(2L).build());
    private static final BusinessException DUPLICATED_RELATION = new BusinessException(
            TechnicalMessage.ALREADY_EXISTS, "Capacity is already associated with the bootcamp", "capacityId");
    private static final TechnicalException TECHNICAL_ERROR = new TechnicalException(
            new IllegalStateException("Connection refused"), TechnicalMessage.INTERNAL_ERROR);

    @Mock
    private CapacityServicePort capacityServicePort;

    @Mock
    private CapacityBootcampPersistencePort capacityBootcampPersistencePort;

    @InjectMocks
    private CapacityBootcampUseCase capacityBootcampUseCase;

    @Test
    void shouldReturnSavedRelationsWhenCapacitiesExist() {
        when(capacityServicePort.countByIds(CAPACITY_IDS)).thenReturn(Mono.just(2L));
        when(capacityBootcampPersistencePort.saveAll(NEW_RELATIONS)).thenReturn(Flux.fromIterable(SAVED_RELATIONS));

        StepVerifier.create(capacityBootcampUseCase.registerCapacityBootcamps(NEW_RELATIONS))
                .expectNextSequence(SAVED_RELATIONS)
                .verifyComplete();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validRelations")
    void shouldSaveRelationsWhenCapacityCountIsValid(String scenario, List<CapacityBootcamp> relations,
                                                     Set<Long> capacityIds) {
        when(capacityServicePort.countByIds(capacityIds)).thenReturn(Mono.just((long) capacityIds.size()));
        when(capacityBootcampPersistencePort.saveAll(relations)).thenReturn(Flux.fromIterable(relations));

        StepVerifier.create(capacityBootcampUseCase.registerCapacityBootcamps(relations))
                .expectNextSequence(relations)
                .verifyComplete();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRelations")
    void shouldReturnErrorWhenRelationsAreInvalid(String scenario, List<CapacityBootcamp> relations,
                                                  String message) {
        StepVerifier.create(capacityBootcampUseCase.registerCapacityBootcamps(relations))
                .expectErrorSatisfies(error -> assertInvalidParameters(error, message, "capacityBootcamps"))
                .verify();

        verifyNoInteractions(capacityServicePort, capacityBootcampPersistencePort);
    }

    @Test
    void shouldNotSaveRelationsWhenSomeCapacityDoesNotExist() {
        when(capacityServicePort.countByIds(CAPACITY_IDS)).thenReturn(Mono.just(1L));

        StepVerifier.create(capacityBootcampUseCase.registerCapacityBootcamps(NEW_RELATIONS))
                .expectErrorSatisfies(error -> assertInvalidParameters(
                        error, "One or more capacities do not exist", "capacityId"))
                .verify();

        verifyNoInteractions(capacityBootcampPersistencePort);
    }

    @Test
    void shouldNotSaveRelationsWhenCapacitiesCannotBeCounted() {
        when(capacityServicePort.countByIds(CAPACITY_IDS)).thenReturn(Mono.error(TECHNICAL_ERROR));

        StepVerifier.create(capacityBootcampUseCase.registerCapacityBootcamps(NEW_RELATIONS))
                .expectErrorMatches(error -> error == TECHNICAL_ERROR)
                .verify();

        verifyNoInteractions(capacityBootcampPersistencePort);
    }

    @Test
    void shouldReturnErrorWhenRelationAlreadyExists() {
        when(capacityServicePort.countByIds(CAPACITY_IDS)).thenReturn(Mono.just(2L));
        when(capacityBootcampPersistencePort.saveAll(NEW_RELATIONS)).thenReturn(Flux.error(DUPLICATED_RELATION));

        StepVerifier.create(capacityBootcampUseCase.registerCapacityBootcamps(NEW_RELATIONS))
                .expectErrorMatches(error -> error == DUPLICATED_RELATION)
                .verify();
    }

    private static Stream<Arguments> validRelations() {
        return Stream.of(
                arguments("one capacity", createRelations(BOOTCAMP_ID, 1L), Set.of(1L)),
                arguments("four capacities", createRelations(BOOTCAMP_ID, 1L, 2L, 3L, 4L), Set.of(1L, 2L, 3L, 4L)),
                arguments("two bootcamps with six relations",
                        Stream.concat(createRelations(BOOTCAMP_ID, 1L, 2L, 3L).stream(),
                                createRelations(OTHER_BOOTCAMP_ID, 1L, 2L, 3L).stream()).toList(),
                        Set.of(1L, 2L, 3L)));
    }

    private static Stream<Arguments> invalidRelations() {
        return Stream.of(
                arguments("no capacities", List.of(), "Each bootcamp must have between 1 and 4 capacities"),
                arguments("five capacities", createRelations(BOOTCAMP_ID, 1L, 2L, 3L, 4L, 5L),
                        "Each bootcamp must have between 1 and 4 capacities"),
                arguments("repeated capacity", createRelations(BOOTCAMP_ID, 1L, 1L),
                        "A bootcamp must not have repeated capacities"));
    }

    private static List<CapacityBootcamp> createRelations(Long bootcampId, Long... capacityIds) {
        return Stream.of(capacityIds)
                .map(capacityId -> aCapacityBootcamp()
                        .withId(null)
                        .withCapacityId(capacityId)
                        .withBootcampId(bootcampId)
                        .build())
                .toList();
    }

    private void assertInvalidParameters(Throwable error, String message, String param) {
        BusinessException exception = assertInstanceOf(BusinessException.class, error);
        assertEquals(TechnicalMessage.INVALID_PARAMETERS, exception.getTechnicalMessage());
        assertEquals(message, exception.getMessage());
        assertEquals(param, exception.getParam());
    }
}