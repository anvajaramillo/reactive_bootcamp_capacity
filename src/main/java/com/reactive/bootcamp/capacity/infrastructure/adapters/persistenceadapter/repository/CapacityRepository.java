package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.repository;

import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.CapacityEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface CapacityRepository extends ReactiveCrudRepository<CapacityEntity, Long> {
}