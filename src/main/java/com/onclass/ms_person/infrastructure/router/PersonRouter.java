package com.onclass.ms_person.infrastructure.router;

import com.onclass.ms_person.domain.model.Person;
import com.onclass.ms_person.infrastructure.adapter.rest.dto.EnrollPersonRequestDto;
import com.onclass.ms_person.infrastructure.exceptionHandler.ErrorResponse;
import com.onclass.ms_person.infrastructure.handler.PersonHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;

@Configuration
public class PersonRouter {

    @Bean
    @RouterOperations({
        @RouterOperation(
            path = "/api/v1/persons/enroll",
            method = RequestMethod.POST,
            beanClass = PersonHandler.class,
            beanMethod = "enrollPerson",
            operation = @Operation(
                operationId = "enrollPerson",
                summary = "Enroll a person into one or more bootcamps",
                requestBody = @RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(implementation = EnrollPersonRequestDto.class))
                ),
                responses = {
                    @ApiResponse(responseCode = "201", description = "Person enrolled successfully",
                        content = @Content(schema = @Schema(implementation = Person.class))),
                    @ApiResponse(responseCode = "400", description = "Validation or business rule violation",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Not found",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "500", description = "Internal server error",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "503", description = "Service Unavailable",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                }
            )
        )
    })
    public RouterFunction<ServerResponse> personRoutes(PersonHandler handler) {
        return RouterFunctions
            .route(POST("/api/v1/persons/enroll"), handler::enrollPerson);
    }
}