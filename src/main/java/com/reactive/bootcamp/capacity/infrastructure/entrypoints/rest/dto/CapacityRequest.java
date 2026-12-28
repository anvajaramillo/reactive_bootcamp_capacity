package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CapacityRequest(

        @NotBlank(message = "Capacity name is required")
        String name,

        @NotBlank(message = "Capacity description is required")
        String description,

        @NotNull(message = "Technology ids are required")
        List<Long> technologyIds) {
}