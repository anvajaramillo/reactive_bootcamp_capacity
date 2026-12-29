package com.reactive.bootcamp.capacity.domain.usecase;

import com.reactive.bootcamp.capacity.domain.enums.CapacitySortField;
import com.reactive.bootcamp.capacity.domain.enums.SortDirection;
import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.capacity.domain.exceptions.BusinessException;
import com.reactive.bootcamp.capacity.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.domain.model.CapacityDetail;
import com.reactive.bootcamp.capacity.domain.model.CapacityTechnologies;
import com.reactive.bootcamp.capacity.domain.model.PageModel;
import com.reactive.bootcamp.capacity.domain.model.builder.PageModelBuilder;
import com.reactive.bootcamp.capacity.domain.spi.CapacityPersistencePort;
import com.reactive.bootcamp.capacity.domain.spi.TechnologyGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Set;

import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityBuilder.aCapacity;
import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityDetailBuilder.aCapacityDetail;
import static com.reactive.bootcamp.capacity.domain.model.builder.CapacityTechnologiesBuilder.aCapacityTechnologies;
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
    private static final BusinessException DUPLICATED_NAME = new BusinessException(
            TechnicalMessage.ALREADY_EXISTS, "Capacity name already exists", "name");
    private static final TechnicalException TECHNICAL_ERROR = new TechnicalException(
            new IllegalStateException("Connection refused"), TechnicalMessage.INTERNAL_ERROR);
    private static final int PAGE = 0;
    private static final int SIZE = 10;
    private static final Long OTHER_CAPACITY_ID = 2L;
    private static final List<Long> PAGE_IDS = List.of(OTHER_CAPACITY_ID, CAPACITY_ID);
    private static final Capacity OTHER_CAPACITY = aCapacity().withId(OTHER_CAPACITY_ID).build();
    private static final CapacityTechnologies CAPACITY_TECHNOLOGIES = aCapacityTechnologies().build();
    private static final CapacityTechnologies OTHER_CAPACITY_TECHNOLOGIES = aCapacityTechnologies()
            .withCapacityId(OTHER_CAPACITY_ID)
            .build();
    private static final CapacityDetail CAPACITY_DETAIL = aCapacityDetail().build();
    private static final CapacityDetail OTHER_CAPACITY_DETAIL = aCapacityDetail().withId(OTHER_CAPACITY_ID).build();
    private static final CapacityDetail DETAIL_WITHOUT_TECHNOLOGIES = aCapacityDetail()
            .withId(OTHER_CAPACITY_ID)
            .withTechnologies(List.of())
            .build();
    private static final PageModel<Capacity> CAPACITIES_PAGE = PageModelBuilder.<Capacity>aPageModel()
            .withContent(List.of(OTHER_CAPACITY, SAVED_CAPACITY))
            .build();
    private static final PageModel<Capacity> EMPTY_PAGE = PageModelBuilder.<Capacity>aPageModel().build();
    private static final Set<Long> CAPACITY_IDS = Set.of(CAPACITY_ID, OTHER_CAPACITY_ID);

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
        when(capacityPersistencePort.save(NEW_CAPACITY)).thenReturn(Mono.error(DUPLICATED_NAME));

        StepVerifier.create(capacityUseCase.registerCapacity(NEW_CAPACITY))
                .expectErrorMatches(error -> error == DUPLICATED_NAME)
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
        when(capacityPersistencePort.save(NEW_CAPACITY)).thenReturn(Mono.just(SAVED_CAPACITY));
        when(technologyGateway.associateTechnologies(CAPACITY_ID, TECHNOLOGY_IDS))
                .thenReturn(Mono.error(TECHNOLOGY_ERROR));
        when(capacityPersistencePort.deleteById(CAPACITY_ID)).thenReturn(Mono.error(TECHNICAL_ERROR));

        StepVerifier.create(capacityUseCase.registerCapacity(NEW_CAPACITY))
                .expectErrorMatches(error -> error == TECHNOLOGY_ERROR)
                .verify();
    }

    @Test
    void shouldReturnPageInRequestedOrderWithTechnologies() {
        mockPage(CAPACITIES_PAGE);
        when(technologyGateway.findTechnologiesByCapacityIds(PAGE_IDS)).thenReturn(Flux.just(
                CAPACITY_TECHNOLOGIES, OTHER_CAPACITY_TECHNOLOGIES));

        StepVerifier.create(listCapacities())
                .expectNext(createDetailsPage(List.of(OTHER_CAPACITY_DETAIL, CAPACITY_DETAIL)))
                .verifyComplete();
    }

    @Test
    void shouldReturnCapacityWithoutTechnologiesWhenTechnologyDoesNotReturnIt() {
        mockPage(CAPACITIES_PAGE);
        when(technologyGateway.findTechnologiesByCapacityIds(PAGE_IDS))
                .thenReturn(Flux.just(CAPACITY_TECHNOLOGIES));

        StepVerifier.create(listCapacities())
                .expectNext(createDetailsPage(List.of(DETAIL_WITHOUT_TECHNOLOGIES, CAPACITY_DETAIL)))
                .verifyComplete();
    }

    @Test
    void shouldNotCallTechnologyWhenPageIsEmpty() {
        mockPage(EMPTY_PAGE);

        StepVerifier.create(listCapacities())
                .expectNext(createDetailsPage(List.of()))
                .verifyComplete();

        verifyNoInteractions(technologyGateway);
    }

    @Test
    void shouldReturnErrorWhenTechnologiesCannotBeRead() {
        mockPage(CAPACITIES_PAGE);
        when(technologyGateway.findTechnologiesByCapacityIds(PAGE_IDS)).thenReturn(Flux.error(TECHNICAL_ERROR));

        StepVerifier.create(listCapacities())
                .expectErrorMatches(error -> error == TECHNICAL_ERROR)
                .verify();
    }

    @Test
    void shouldReturnNumberOfExistingCapacities() {
        when(capacityPersistencePort.countByIds(CAPACITY_IDS)).thenReturn(Mono.just(2L));

        StepVerifier.create(capacityUseCase.countByIds(CAPACITY_IDS))
                .expectNext(2L)
                .verifyComplete();
    }

    private void mockPage(PageModel<Capacity> page) {
        when(capacityPersistencePort.findPage(PAGE, SIZE, CapacitySortField.NAME, SortDirection.ASC))
                .thenReturn(Mono.just(page));
    }

    private Mono<PageModel<CapacityDetail>> listCapacities() {
        return capacityUseCase.listCapacities(PAGE, SIZE, CapacitySortField.NAME, SortDirection.ASC);
    }

    private PageModel<CapacityDetail> createDetailsPage(List<CapacityDetail> details) {
        return PageModelBuilder.<CapacityDetail>aPageModel().withContent(details).build();
    }
}