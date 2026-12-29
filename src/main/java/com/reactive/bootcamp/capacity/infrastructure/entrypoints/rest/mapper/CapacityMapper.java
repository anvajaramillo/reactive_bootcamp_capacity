package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.mapper;

import com.reactive.bootcamp.capacity.domain.enums.CapacitySortField;
import com.reactive.bootcamp.capacity.domain.enums.SortDirection;
import com.reactive.bootcamp.capacity.domain.model.Capacity;
import com.reactive.bootcamp.capacity.domain.model.CapacityDetail;
import com.reactive.bootcamp.capacity.domain.model.PageModel;
import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.CapacityPageResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;

@Mapper(componentModel = "spring")
public interface CapacityMapper {

    @Mapping(target = "id", ignore = true)
    Capacity toModel(CapacityRequest request);

    CapacityResponse toResponse(Capacity capacity);

    CapacityPageResponse toPageResponse(PageModel<CapacityDetail> page);

    @ValueMapping(source = "name", target = "NAME")
    @ValueMapping(source = "technologyCount", target = "TECHNOLOGY_COUNT")
    @ValueMapping(source = MappingConstants.ANY_REMAINING, target = MappingConstants.THROW_EXCEPTION)
    CapacitySortField toSortField(String sortBy);

    @ValueMapping(source = "asc", target = "ASC")
    @ValueMapping(source = "desc", target = "DESC")
    @ValueMapping(source = MappingConstants.ANY_REMAINING, target = MappingConstants.THROW_EXCEPTION)
    SortDirection toSortDirection(String direction);
}