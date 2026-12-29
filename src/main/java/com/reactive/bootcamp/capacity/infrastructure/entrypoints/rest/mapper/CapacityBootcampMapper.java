package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.mapper;

import com.reactive.bootcamp.capacity.domain.model.BootcampCapacities;
import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.BootcampCapacitiesResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CapacityBootcampMapper {

    CapacityBootcamp toModel(CapacityBootcampRequest request);

    List<CapacityBootcamp> toModels(List<CapacityBootcampRequest> requests);

    CapacityBootcampResponse toResponse(CapacityBootcamp capacityBootcamp);

    BootcampCapacitiesResponse toResponse(BootcampCapacities bootcampCapacities);
}