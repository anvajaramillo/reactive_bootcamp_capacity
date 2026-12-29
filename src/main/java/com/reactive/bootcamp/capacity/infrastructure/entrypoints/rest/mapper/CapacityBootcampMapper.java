package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.mapper;

import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CapacityBootcampMapper {

    @Mapping(target = "id", ignore = true)
    CapacityBootcamp toModel(CapacityBootcampRequest request);

    List<CapacityBootcamp> toModels(List<CapacityBootcampRequest> requests);

    CapacityBootcampResponse toResponse(CapacityBootcamp capacityBootcamp);
}