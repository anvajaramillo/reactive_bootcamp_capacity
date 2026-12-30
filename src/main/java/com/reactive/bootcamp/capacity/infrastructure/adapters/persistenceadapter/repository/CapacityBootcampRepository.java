package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.repository;

import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.CapacityBootcampEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface CapacityBootcampRepository extends ReactiveCrudRepository<CapacityBootcampEntity, Long> {

    @Query("""
            SELECT cb.id, cb.bootcamp_id, c.id AS capacity_id, c.name AS capacity_name,
                   c.description AS capacity_description
            FROM capacity_bootcamp cb
            JOIN capacity c ON c.id = cb.capacity_id
            WHERE cb.bootcamp_id IN (:bootcampIds)
            """)
    Flux<CapacityBootcampEntity> findCapacitiesByBootcampIds(Set<Long> bootcampIds);

    @Query("""
            SELECT cb.capacity_id
            FROM capacity_bootcamp cb
            WHERE cb.bootcamp_id = :bootcampId
              AND NOT EXISTS (
                  SELECT 1
                  FROM capacity_bootcamp other
                  WHERE other.capacity_id = cb.capacity_id
                    AND other.bootcamp_id <> :bootcampId)
            """)
    Flux<Long> findExclusiveCapacityIds(Long bootcampId);

    @Modifying
    @Query("DELETE FROM capacity_bootcamp WHERE bootcamp_id = :bootcampId")
    Mono<Void> deleteByBootcampId(Long bootcampId);
}