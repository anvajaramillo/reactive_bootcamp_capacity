package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto;

import jakarta.validation.constraints.NotNull;

public record CapacityBootcampRequest(

        @NotNull(message = "Capacity id is required")
        Long capacityId,

        @NotNull(message = "Bootcamp id is required")
        Long bootcampId) {
}