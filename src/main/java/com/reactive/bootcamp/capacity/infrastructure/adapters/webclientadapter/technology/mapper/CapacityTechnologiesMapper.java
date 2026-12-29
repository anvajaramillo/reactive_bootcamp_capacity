package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.mapper;

import com.reactive.bootcamp.capacity.domain.model.CapacityTechnologies;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.CapacityTechnologiesResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CapacityTechnologiesMapper {

    CapacityTechnologies toModel(CapacityTechnologiesResponse response);
}
