package com.reactive.bootcamp.capacity.domain.model;

import java.util.List;

public record PageModel<T>(List<T> content, int page, int size, long totalElements) {
}
