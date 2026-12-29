package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest;

import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampsRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.handler.CapacityBootcampHandler;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.util.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterCapacityBootcamp {

    private static final String CAPACITY_BOOTCAMPS_PATH = "/capacities/bootcamps";

    @Bean
    @RouterOperation(path = CAPACITY_BOOTCAMPS_PATH, method = RequestMethod.POST, operation = @Operation(
            operationId = "registerCapacityBootcamps",
            summary = "Associate capacities with bootcamps",
            tags = "Capacities",
            parameters = @Parameter(
                    in = ParameterIn.HEADER,
                    name = "x-message-id",
                    description = "Request identifier. Generated when it is not sent"),
            requestBody = @RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = CapacityBootcampsRequest.class))),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Capacities associated with the bootcamps",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    array = @ArraySchema(schema = @Schema(
                                            implementation = CapacityBootcampResponse.class)))),
                    @ApiResponse(responseCode = "400", description = "Invalid request or capacities that do not exist",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = APIResponse.class))),
                    @ApiResponse(responseCode = "409", description = "Capacity is already associated with the bootcamp",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = APIResponse.class))),
                    @ApiResponse(responseCode = "500", description = "Unexpected error",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = APIResponse.class)))
            }))
    public RouterFunction<ServerResponse> capacityBootcampRouterFunction(
            CapacityBootcampHandler capacityBootcampHandler) {
        return route(POST(CAPACITY_BOOTCAMPS_PATH), capacityBootcampHandler::registerCapacityBootcamps);
    }
}