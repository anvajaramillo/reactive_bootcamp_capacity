package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto;

import java.util.List;

public record TechnologyErrorResponse(List<ErrorDetail> errors) {

    public record ErrorDetail(String param, String message) {
    }
}
