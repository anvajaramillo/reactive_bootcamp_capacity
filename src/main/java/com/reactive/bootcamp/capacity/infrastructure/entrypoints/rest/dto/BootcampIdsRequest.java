package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record BootcampIdsRequest(

        @NotEmpty(message = "Bootcamp ids are required")
        Set<Long> bootcampIds) {
}