package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.repository;

import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.CapacityEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

public interface CapacityRepository extends R2dbcRepository<CapacityEntity, Long> {
}