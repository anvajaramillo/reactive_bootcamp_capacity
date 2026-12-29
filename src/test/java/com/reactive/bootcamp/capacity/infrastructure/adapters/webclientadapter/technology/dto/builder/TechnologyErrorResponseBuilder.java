package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder;

import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.TechnologyErrorResponse;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.TechnologyErrorResponse.ErrorDetail;

import java.util.List;

import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder.ErrorDetailBuilder.anErrorDetail;

public class TechnologyErrorResponseBuilder {

    private List<ErrorDetail> errors = List.of(anErrorDetail().build());

    public static TechnologyErrorResponseBuilder aTechnologyErrorResponse() {
        return new TechnologyErrorResponseBuilder();
    }

    public TechnologyErrorResponseBuilder withErrors(List<ErrorDetail> errors) {
        this.errors = errors;
        return this;
    }

    public TechnologyErrorResponse build() {
        return new TechnologyErrorResponse(errors);
    }
}