package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest;

import com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.dto.CapacityPageResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.handler.CapacityHandler;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.util.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterCapacity {

    private static final String CAPACITIES_PATH = "/capacities";

    @Bean
    @RouterOperations({
            @RouterOperation(path = CAPACITIES_PATH, method = RequestMethod.POST, operation = @Operation(
                    operationId = "registerCapacity",
                    summary = "Register a capacity with its technologies",
                    tags = "Capacities",
                    parameters = @Parameter(
                            in = ParameterIn.HEADER,
                            name = "x-message-id",
                            description = "Request identifier. Generated when it is not sent"),
                    requestBody = @RequestBody(
                            required = true,
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = CapacityRequest.class))),
                    responses = {
                            @ApiResponse(responseCode = "201", description = "Capacity created",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = CapacityResponse.class))),
                            @ApiResponse(responseCode = "400", description = "Invalid request or technologies rejected",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class))),
                            @ApiResponse(responseCode = "409", description = "Capacity name already exists",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class))),
                            @ApiResponse(responseCode = "500", description = "Unexpected error",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class)))
                    })),
            @RouterOperation(path = CAPACITIES_PATH, method = RequestMethod.GET, operation = @Operation(
                    operationId = "listCapacities",
                    summary = "List capacities with their technologies",
                    tags = "Capacities",
                    parameters = {
                            @Parameter(
                                    in = ParameterIn.HEADER,
                                    name = "x-message-id",
                                    description = "Request identifier. Generated when it is not sent"),
                            @Parameter(
                                    in = ParameterIn.QUERY,
                                    name = "page",
                                    description = "Page number, starting at 0",
                                    schema = @Schema(type = "integer", defaultValue = "0", minimum = "0")),
                            @Parameter(
                                    in = ParameterIn.QUERY,
                                    name = "size",
                                    description = "Capacities per page",
                                    schema = @Schema(type = "integer", defaultValue = "10",
                                            minimum = "1", maximum = "50")),
                            @Parameter(
                                    in = ParameterIn.QUERY,
                                    name = "sortBy",
                                    description = "Field used to sort",
                                    schema = @Schema(type = "string", defaultValue = "name",
                                            allowableValues = {"name", "technologyCount"})),
                            @Parameter(
                                    in = ParameterIn.QUERY,
                                    name = "direction",
                                    description = "Sort direction",
                                    schema = @Schema(type = "string", defaultValue = "asc",
                                            allowableValues = {"asc", "desc"}))
                    },
                    responses = {
                            @ApiResponse(responseCode = "200", description = "Page of capacities",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = CapacityPageResponse.class))),
                            @ApiResponse(responseCode = "400", description = "Invalid request",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class))),
                            @ApiResponse(responseCode = "500", description = "Unexpected error",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class)))
                    }))
    })
    public RouterFunction<ServerResponse> capacityRouterFunction(CapacityHandler capacityHandler) {
        return route(POST(CAPACITIES_PATH), capacityHandler::registerCapacity)
                .andRoute(GET(CAPACITIES_PATH), capacityHandler::listCapacities);
    }
}