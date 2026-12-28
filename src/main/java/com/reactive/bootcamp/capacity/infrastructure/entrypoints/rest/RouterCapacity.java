package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest;

import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.handler.CapacityHandler;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.util.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterCapacity {

    private static final String CAPACITIES_PATH = "/capacities";

    @Bean
    @RouterOperation(operation = @Operation(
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
                                    schemaProperties = {
                                            @SchemaProperty(name = "code", schema = @Schema(type = "string")),
                                            @SchemaProperty(name = "message", schema = @Schema(type = "string")),
                                            @SchemaProperty(name = "identifier", schema = @Schema(type = "string")),
                                            @SchemaProperty(name = "date", schema = @Schema(type = "string")),
                                            @SchemaProperty(name = "data",
                                                    schema = @Schema(implementation = CapacityResponse.class))
                                    })),
                    @ApiResponse(responseCode = "400", description = "Invalid request or technologies rejected",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = APIResponse.class))),
                    @ApiResponse(responseCode = "409", description = "Capacity name already exists or repeated technology",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = APIResponse.class))),
                    @ApiResponse(responseCode = "500", description = "Unexpected error",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = APIResponse.class)))
            }))
    public RouterFunction<ServerResponse> capacityRouterFunction(CapacityHandler capacityHandler) {
        return route(POST(CAPACITIES_PATH), capacityHandler::registerCapacity);
    }
}