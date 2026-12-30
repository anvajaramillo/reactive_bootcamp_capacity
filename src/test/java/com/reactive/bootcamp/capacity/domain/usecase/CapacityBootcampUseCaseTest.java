package com.reactive.bootcamp.capacity.domain.usecase;

import com.reactive.bootcamp.capacity.domain.api.CapacityServicePort;
import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.domain.model.BootcampCapacities;
import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import com.reactive.bootcamp.capacity.domain.model.CapacityDetail;
import com.reactive.bootcamp.capacity.domain.model.CapacityTechnologies;
import com.reactive.bootcamp.capacity.domain.spi.CapacityBootcampPersistencePort;
import com.reactive.bootcamp.capacity.domain.spi.TechnologyGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.reactive.bootcamp.capacity.domain.model.builder.BootcampCapacitiesBuilder.aBootcampCapacities;
import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityBootcampBuilder.aCapacityBootcamp;
import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityDetailBuilder.aCapacityDetail;
import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityTechnologiesBuilder.aCapacityTechnologies;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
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
    private static final Long CAPACITY_ID = 1L;
    private static final Long OTHER_CAPACITY_ID = 2L;
    private static final Set<Long> BOOTCAMP_IDS = Set.of(BOOTCAMP_ID, OTHER_BOOTCAMP_ID);
    private static final List<Long> FOUND_CAPACITY_IDS = List.of(CAPACITY_ID, OTHER_CAPACITY_ID);
    private static final List<CapacityBootcamp> FOUND_RELATIONS = List.of(
            createFoundRelation(BOOTCAMP_ID, CAPACITY_ID, "Backend", "Backend development"),
            createFoundRelation(OTHER_BOOTCAMP_ID, CAPACITY_ID, "Backend", "Backend development"),
            createFoundRelation(BOOTCAMP_ID, OTHER_CAPACITY_ID, "Frontend", "Frontend development"));
    private static final CapacityTechnologies CAPACITY_TECHNOLOGIES = aCapacityTechnologies().build();
    private static final CapacityTechnologies OTHER_CAPACITY_TECHNOLOGIES = aCapacityTechnologies()
            .withCapacityId(OTHER_CAPACITY_ID)
            .build();
    private static final CapacityDetail BACKEND = aCapacityDetail().build();
    private static final CapacityDetail FRONTEND = aCapacityDetail()
            .withId(OTHER_CAPACITY_ID)
            .withName("Frontend")
            .withDescription("Frontend development")
            .build();
    private static final CapacityDetail FRONTEND_WITHOUT_TECHNOLOGIES = aCapacityDetail()
            .withId(OTHER_CAPACITY_ID)
            .withName("Frontend")
            .withDescription("Frontend development")
            .withTechnologies(List.of())
            .build();
    private static final BootcampCapacities OTHER_BOOTCAMP_CAPACITIES = aBootcampCapacities()
            .withBootcampId(OTHER_BOOTCAMP_ID)
            .build();

    @Mock
    private CapacityServicePort capacityServicePort;

    @Mock
    private CapacityBootcampPersistencePort capacityBootcampPersistencePort;

    @Mock
    private TechnologyGateway technologyGateway;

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

    @Test
    void shouldGroupCapacitiesByBootcampWithTheirTechnologies() {
        when(capacityBootcampPersistencePort.findCapacitiesByBootcampIds(BOOTCAMP_IDS))
                .thenReturn(Flux.fromIterable(FOUND_RELATIONS));
        when(technologyGateway.findTechnologiesByCapacityIds(FOUND_CAPACITY_IDS))
                .thenReturn(Flux.just(CAPACITY_TECHNOLOGIES, OTHER_CAPACITY_TECHNOLOGIES));

        StepVerifier.create(findCapacities())
                .expectNext(Set.of(
                        aBootcampCapacities().withCapacities(List.of(BACKEND, FRONTEND)).build(),
                        OTHER_BOOTCAMP_CAPACITIES))
                .verifyComplete();

        verify(technologyGateway, times(1)).findTechnologiesByCapacityIds(FOUND_CAPACITY_IDS);
    }

    @Test
    void shouldReturnEmptyTechnologiesWhenCapacityHasNone() {
        when(capacityBootcampPersistencePort.findCapacitiesByBootcampIds(BOOTCAMP_IDS))
                .thenReturn(Flux.fromIterable(FOUND_RELATIONS));
        when(technologyGateway.findTechnologiesByCapacityIds(FOUND_CAPACITY_IDS))
                .thenReturn(Flux.just(CAPACITY_TECHNOLOGIES));

        StepVerifier.create(findCapacities())
                .expectNext(Set.of(
                        aBootcampCapacities().withCapacities(List.of(BACKEND, FRONTEND_WITHOUT_TECHNOLOGIES)).build(),
                        OTHER_BOOTCAMP_CAPACITIES))
                .verifyComplete();
    }

    @Test
    void shouldNotFindTechnologiesWhenBootcampsHaveNoCapacities() {
        when(capacityBootcampPersistencePort.findCapacitiesByBootcampIds(BOOTCAMP_IDS)).thenReturn(Flux.empty());

        StepVerifier.create(capacityBootcampUseCase.findCapacitiesByBootcampIds(BOOTCAMP_IDS))
                .verifyComplete();

        verifyNoInteractions(technologyGateway);
    }

    @Test
    void shouldNotFindTechnologiesWhenCapacitiesCannotBeFound() {
        when(capacityBootcampPersistencePort.findCapacitiesByBootcampIds(BOOTCAMP_IDS))
                .thenReturn(Flux.error(TECHNICAL_ERROR));

        StepVerifier.create(capacityBootcampUseCase.findCapacitiesByBootcampIds(BOOTCAMP_IDS))
                .expectErrorMatches(error -> error == TECHNICAL_ERROR)
                .verify();

        verifyNoInteractions(technologyGateway);
    }

    @Test
    void shouldReturnErrorWhenTechnologiesCannotBeFound() {
        when(capacityBootcampPersistencePort.findCapacitiesByBootcampIds(BOOTCAMP_IDS))
                .thenReturn(Flux.fromIterable(FOUND_RELATIONS));
        when(technologyGateway.findTechnologiesByCapacityIds(FOUND_CAPACITY_IDS))
                .thenReturn(Flux.error(TECHNICAL_ERROR));

        StepVerifier.create(capacityBootcampUseCase.findCapacitiesByBootcampIds(BOOTCAMP_IDS))
                .expectErrorMatches(error -> error == TECHNICAL_ERROR)
                .verify();
    }

    @Test
    void shouldDeleteTechnologiesBeforeCapacities() {
        when(capacityBootcampPersistencePort.findExclusiveCapacityIds(BOOTCAMP_ID))
                .thenReturn(Flux.fromIterable(FOUND_CAPACITY_IDS));
        when(technologyGateway.deleteTechnologiesByCapacityIds(FOUND_CAPACITY_IDS)).thenReturn(Mono.empty());
        when(capacityBootcampPersistencePort.deleteByBootcampId(BOOTCAMP_ID, FOUND_CAPACITY_IDS))
                .thenReturn(Mono.empty());

        StepVerifier.create(capacityBootcampUseCase.deleteCapacitiesByBootcampId(BOOTCAMP_ID))
                .verifyComplete();

        InOrder inOrder = inOrder(technologyGateway, capacityBootcampPersistencePort);
        inOrder.verify(technologyGateway).deleteTechnologiesByCapacityIds(FOUND_CAPACITY_IDS);
        inOrder.verify(capacityBootcampPersistencePort).deleteByBootcampId(BOOTCAMP_ID, FOUND_CAPACITY_IDS);
    }

    @Test
    void shouldNotDeleteTechnologiesWhenBootcampHasNoExclusiveCapacities() {
        when(capacityBootcampPersistencePort.findExclusiveCapacityIds(BOOTCAMP_ID)).thenReturn(Flux.empty());
        when(capacityBootcampPersistencePort.deleteByBootcampId(BOOTCAMP_ID, List.of())).thenReturn(Mono.empty());

        StepVerifier.create(capacityBootcampUseCase.deleteCapacitiesByBootcampId(BOOTCAMP_ID))
                .verifyComplete();

        verify(capacityBootcampPersistencePort, times(1)).deleteByBootcampId(BOOTCAMP_ID, List.of());
        verifyNoInteractions(technologyGateway);
    }

    @Test
    void shouldNotDeleteAnythingWhenExclusiveCapacitiesCannotBeFound() {
        when(capacityBootcampPersistencePort.findExclusiveCapacityIds(BOOTCAMP_ID))
                .thenReturn(Flux.error(TECHNICAL_ERROR));

        assertDeleteFails();

        verifyNoInteractions(technologyGateway);
        verify(capacityBootcampPersistencePort, never()).deleteByBootcampId(any(), anyList());
    }

    @Test
    void shouldNotDeleteCapacitiesWhenTechnologiesCannotBeDeleted() {
        when(capacityBootcampPersistencePort.findExclusiveCapacityIds(BOOTCAMP_ID))
                .thenReturn(Flux.fromIterable(FOUND_CAPACITY_IDS));
        when(technologyGateway.deleteTechnologiesByCapacityIds(FOUND_CAPACITY_IDS))
                .thenReturn(Mono.error(TECHNICAL_ERROR));

        assertDeleteFails();

        verify(capacityBootcampPersistencePort, never()).deleteByBootcampId(any(), anyList());
    }

    @Test
    void shouldReturnErrorWhenCapacitiesCannotBeDeleted() {
        when(capacityBootcampPersistencePort.findExclusiveCapacityIds(BOOTCAMP_ID))
                .thenReturn(Flux.fromIterable(FOUND_CAPACITY_IDS));
        when(technologyGateway.deleteTechnologiesByCapacityIds(FOUND_CAPACITY_IDS)).thenReturn(Mono.empty());
        when(capacityBootcampPersistencePort.deleteByBootcampId(BOOTCAMP_ID, FOUND_CAPACITY_IDS))
                .thenReturn(Mono.error(TECHNICAL_ERROR));

        assertDeleteFails();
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

    private Mono<Set<BootcampCapacities>> findCapacities() {
        return capacityBootcampUseCase.findCapacitiesByBootcampIds(BOOTCAMP_IDS)
                .collect(Collectors.toSet());
    }

    private static CapacityBootcamp createFoundRelation(Long bootcampId, Long capacityId, String capacityName,
                                                        String capacityDescription) {
        return aCapacityBootcamp()
                .withBootcampId(bootcampId)
                .withCapacityId(capacityId)
                .withCapacityName(capacityName)
                .withCapacityDescription(capacityDescription)
                .build();
    }

    private void assertDeleteFails() {
        StepVerifier.create(capacityBootcampUseCase.deleteCapacitiesByBootcampId(BOOTCAMP_ID))
                .expectErrorMatches(error -> error == TECHNICAL_ERROR)
                .verify();
    }
}