package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.repository;

import com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity.CapacityEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;

public interface CapacityRepository extends R2dbcRepository<CapacityEntity, Long> {

    Mono<Long> countByIdIn(Set<Long> ids);

    @Modifying
    @Query("""
            DELETE FROM capacity c
            WHERE c.id IN (:ids)
              AND NOT EXISTS (
                  SELECT 1
                  FROM capacity_bootcamp cb
                  WHERE cb.capacity_id = c.id)
            """)
    Mono<Void> deleteUnusedByIds(List<Long> ids);
}