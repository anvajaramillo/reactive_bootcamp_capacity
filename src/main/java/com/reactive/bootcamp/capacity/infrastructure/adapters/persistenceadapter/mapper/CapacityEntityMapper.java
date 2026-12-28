package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.mapper;

import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.CapacityEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CapacityEntityMapper {

    @Mapping(target = "technologyIds", ignore = true)
    Capacity toModel(CapacityEntity entity);

    CapacityEntity toEntity(Capacity capacity);
}