package com.reactive.bootcamp.capacity.infrastructure.adapters.persistenceadapter.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

@Table("capacity_bootcamp")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CapacityBootcampEntity {

    @Id
    private Long id;
    private Long capacityId;
    private Long bootcampId;
    @ReadOnlyProperty
    private String capacityName;
    @ReadOnlyProperty
    private String capacityDescription;
}