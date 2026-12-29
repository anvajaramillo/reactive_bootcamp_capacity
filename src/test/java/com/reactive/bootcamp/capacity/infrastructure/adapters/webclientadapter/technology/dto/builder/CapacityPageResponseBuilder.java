package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder;

import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.CapacityDetailResponse;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.CapacityPageResponse;

import java.util.List;

import static com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.builder.CapacityDetailResponseBuilder.aCapacityDetailResponse;

public class CapacityPageResponseBuilder {

    private List<CapacityDetailResponse> content = List.of(aCapacityDetailResponse().build());
    private int page = 0;
    private int size = 10;
    private long totalElements = 2;

    public static CapacityPageResponseBuilder aCapacityPageResponse() {
        return new CapacityPageResponseBuilder();
    }

    public CapacityPageResponseBuilder withContent(List<CapacityDetailResponse> content) {
        this.content = content;
        return this;
    }

    public CapacityPageResponseBuilder withPage(int page) {
        this.page = page;
        return this;
    }

    public CapacityPageResponseBuilder withSize(int size) {
        this.size = size;
        return this;
    }

    public CapacityPageResponseBuilder withTotalElements(long totalElements) {
        this.totalElements = totalElements;
        return this;
    }

    public CapacityPageResponse build() {
        return new CapacityPageResponse(content, page, size, totalElements);
    }
}