package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CapacityBootcampsRequest(

        @NotNull(message = "Capacity bootcamps are required")
        List<@NotNull(message = "Capacity bootcamp must not be null") @Valid CapacityBootcampRequest>
        capacityBootcamps) {
}