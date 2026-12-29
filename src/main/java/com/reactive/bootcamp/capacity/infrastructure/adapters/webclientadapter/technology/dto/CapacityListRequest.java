package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

public record CapacityListRequest(

        @Min(value = 0, message = "Page must be 0 or greater")
        int page,

        @Min(value = 1, message = "Size must be at least 1")
        @Max(value = 50, message = "Size must be at most 50")
        int size,

        @Pattern(regexp = "name|technologyCount", message = "Sort by must be name or technologyCount")
        String sortBy,

        @Pattern(regexp = "asc|desc", message = "Direction must be asc or desc")
        String direction) {
}
