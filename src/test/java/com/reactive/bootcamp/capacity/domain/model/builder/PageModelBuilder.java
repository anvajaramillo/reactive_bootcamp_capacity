package com.reactive.bootcamp.capacity.domain.model.builder;

import com.reactive.bootcamp.capacity.domain.model.PageModel;

import java.util.List;

public class PageModelBuilder<T> {

    private List<T> content = List.of();
    private int page = 0;
    private int size = 10;
    private long totalElements = 2;

    public static <T> PageModelBuilder<T> aPageModel() {
        return new PageModelBuilder<>();
    }

    public PageModelBuilder<T> withContent(List<T> content) {
        this.content = content;
        return this;
    }

    public PageModelBuilder<T> withPage(int page) {
        this.page = page;
        return this;
    }

    public PageModelBuilder<T> withSize(int size) {
        this.size = size;
        return this;
    }

    public PageModelBuilder<T> withTotalElements(long totalElements) {
        this.totalElements = totalElements;
        return this;
    }

    public PageModel<T> build() {
        return new PageModel<>(content, page, size, totalElements);
    }
}