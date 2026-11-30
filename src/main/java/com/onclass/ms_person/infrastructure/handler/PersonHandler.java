package com.onclass.ms_person.infrastructure.handler;

import com.onclass.ms_person.application.usecase.EnrollPersonWithBootcampsUseCase;
import com.onclass.ms_person.infrastructure.adapter.rest.dto.EnrollPersonRequestDto;
import com.onclass.ms_person.infrastructure.adapter.rest.mapper.PersonRestMapper;
import com.onclass.ms_person.infrastructure.validation.ValidationDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class PersonHandler {

    private final EnrollPersonWithBootcampsUseCase enrollPersonWithBootcampsUseCase;
    private final PersonRestMapper personRestMapper;
    private final ValidationDto validationDto;

    public Mono<ServerResponse> enrollPerson(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(EnrollPersonRequestDto.class)
            .flatMap(validationDto::validate)
            .flatMap(enrollPersonRequestDto ->
                enrollPersonWithBootcampsUseCase.enroll(personRestMapper
                    .toDomain(enrollPersonRequestDto), enrollPersonRequestDto.getBootcampIds())
            )
            .flatMap(savedPerson -> ServerResponse.status(HttpStatus.CREATED).bodyValue(savedPerson));
    }
}