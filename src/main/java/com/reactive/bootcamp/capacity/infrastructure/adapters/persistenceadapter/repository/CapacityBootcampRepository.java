package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.repository;

import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.CapacityBootcampEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface CapacityBootcampRepository extends ReactiveCrudRepository<CapacityBootcampEntity, Long> {
}