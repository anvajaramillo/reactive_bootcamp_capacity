package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.mapper;

import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CapacityMapper {

    @Mapping(target = "id", ignore = true)
    Capacity toModel(CapacityRequest request);

    CapacityResponse toResponse(Capacity capacity);
}