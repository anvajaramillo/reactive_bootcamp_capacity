package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder;

import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.TechnologyErrorResponse.ErrorDetail;

public class ErrorDetailBuilder {

    private String param = "technologyId";
    private String message = "One or more technologies do not exist";

    public static ErrorDetailBuilder anErrorDetail() {
        return new ErrorDetailBuilder();
    }

    public ErrorDetailBuilder withParam(String param) {
        this.param = param;
        return this;
    }

    public ErrorDetailBuilder withMessage(String message) {
        this.message = message;
        return this;
    }

    public ErrorDetail build() {
        return new ErrorDetail(param, message);
    }
}