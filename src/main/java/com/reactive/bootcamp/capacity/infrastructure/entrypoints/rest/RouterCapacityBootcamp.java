package com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest;

import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.BootcampCapacitiesResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampResponse;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.dto.CapacityBootcampsRequest;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.handler.CapacityBootcampHandler;
import com.reactive.bootcamp.capacity.infrastructure.entrypoints.rest.util.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.Explode;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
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

import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterCapacityBootcamp {

    private static final String CAPACITY_BOOTCAMPS_PATH = "/capacities/bootcamps";
    private static final String BOOTCAMP_PATH = CAPACITY_BOOTCAMPS_PATH + "/{bootcampId}";

    @Bean
    @RouterOperations({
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
                    })),
            @RouterOperation(path = CAPACITY_BOOTCAMPS_PATH, method = RequestMethod.GET, operation = @Operation(
                    operationId = "findCapacitiesByBootcampIds",
                    summary = "Get the capacities of each bootcamp with their technologies",
                    tags = "Capacities",
                    parameters = {
                            @Parameter(
                                    in = ParameterIn.HEADER,
                                    name = "x-message-id",
                                    description = "Request identifier. Generated when it is not sent"),
                            @Parameter(
                                    in = ParameterIn.QUERY,
                                    name = "bootcampIds",
                                    required = true,
                                    explode = Explode.FALSE,
                                    description = "Bootcamp ids separated by commas",
                                    array = @ArraySchema(schema = @Schema(type = "integer", format = "int64")))
                    },
                    responses = {
                            @ApiResponse(responseCode = "200", description = "Capacities grouped by bootcamp",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            array = @ArraySchema(schema = @Schema(
                                                    implementation = BootcampCapacitiesResponse.class)))),
                            @ApiResponse(responseCode = "400", description = "Invalid request",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class))),
                            @ApiResponse(responseCode = "500", description = "Unexpected error",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class)))
                    })),
            @RouterOperation(path = BOOTCAMP_PATH, method = RequestMethod.DELETE, operation = @Operation(
                    operationId = "deleteCapacitiesByBootcampId",
                    summary = "Delete the capacities used only by the given bootcamp",
                    tags = "Capacities",
                    parameters = {
                            @Parameter(
                                    in = ParameterIn.HEADER,
                                    name = "x-message-id",
                                    description = "Request identifier. Generated when it is not sent"),
                            @Parameter(
                                    in = ParameterIn.PATH,
                                    name = "bootcampId",
                                    required = true,
                                    description = "Bootcamp id",
                                    schema = @Schema(type = "integer", format = "int64"))
                    },
                    responses = {
                            @ApiResponse(responseCode = "204", description = "Capacities deleted", content = @Content),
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
    public RouterFunction<ServerResponse> capacityBootcampRouterFunction(
            CapacityBootcampHandler capacityBootcampHandler) {
        return route(POST(CAPACITY_BOOTCAMPS_PATH), capacityBootcampHandler::registerCapacityBootcamps)
                .andRoute(GET(CAPACITY_BOOTCAMPS_PATH), capacityBootcampHandler::findCapacitiesByBootcampIds)
                .andRoute(DELETE(BOOTCAMP_PATH), capacityBootcampHandler::deleteCapacitiesByBootcampId);
    }
}