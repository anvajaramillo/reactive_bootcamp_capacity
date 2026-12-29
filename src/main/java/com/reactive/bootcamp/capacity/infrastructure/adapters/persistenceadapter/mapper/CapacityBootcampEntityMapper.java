package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.mapper;

import com.reactive.bootcamp.capacity.domain.model.CapacityBootcamp;
import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.CapacityBootcampEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CapacityBootcampEntityMapper {

    CapacityBootcamp toModel(CapacityBootcampEntity entity);

    CapacityBootcampEntity toEntity(CapacityBootcamp capacityBootcamp);

    List<CapacityBootcampEntity> toEntities(List<CapacityBootcamp> capacityBootcamps);
}