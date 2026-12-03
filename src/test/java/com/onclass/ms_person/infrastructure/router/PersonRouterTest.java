package com.onclass.ms_person.infrastructure.router;

import com.onclass.ms_person.application.usecase.EnrollPersonWithBootcampsUseCase;
import com.onclass.ms_person.domain.exception.BusinessException;
import com.onclass.ms_person.domain.exception.ErrorCode;
import com.onclass.ms_person.domain.model.Person;
import com.onclass.ms_person.infrastructure.adapter.rest.dto.EnrollPersonRequestDto;
import com.onclass.ms_person.infrastructure.adapter.rest.mapper.PersonRestMapper;
import com.onclass.ms_person.infrastructure.exceptionHandler.GlobalErrorWebExceptionHandler;
import com.onclass.ms_person.infrastructure.handler.PersonHandler;
import com.onclass.ms_person.infrastructure.validation.ValidationDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@WebFluxTest
@Import({
    PersonRouter.class,
    PersonHandler.class,
    PersonRestMapper.class,
    ValidationDto.class,
    GlobalErrorWebExceptionHandler.class,
    WebProperties.Resources.class
})
public class PersonRouterTest {

    private static final String ENROLL_PERSON_PATH = "/api/v1/persons/enroll";

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private EnrollPersonWithBootcampsUseCase enrollPersonWithBootcampsUseCase;

    @Test
    void enrollPersonSuccess() {
        EnrollPersonRequestDto request = new EnrollPersonRequestDto(
            "Gustavo Pinto",
            "gustavo@example.com",
            29,
            List.of(1L, 2L)
        );

        Person savedPerson = new Person(
            1L,
            "Gustavo Pinto",
            "gustavo@example.com",
            28
        );

        when(enrollPersonWithBootcampsUseCase.enroll(any(Person.class), eq(List.of(1L, 2L))))
            .thenReturn(Mono.just(savedPerson));

        webTestClient.post()
            .uri(ENROLL_PERSON_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isCreated()
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id").isEqualTo(1)
            .jsonPath("$.name").isEqualTo("Gustavo Pinto")
            .jsonPath("$.email").isEqualTo("gustavo@example.com")
            .jsonPath("$.age").isEqualTo(28);
    }

    @Test
    void errorWhenBusinessException() {
        EnrollPersonRequestDto request = new EnrollPersonRequestDto(
            "Gustavo Pinto",
            "gustavo@example.com",
            29,
            List.of(1L, 2L)
        );

        ErrorCode expectedError = ErrorCode.BOOTCAMP_DATES_OVERLAP;

        when(enrollPersonWithBootcampsUseCase.enroll(any(Person.class), eq(List.of(1L, 2L))))
            .thenReturn(Mono.error(new BusinessException(expectedError)));

        webTestClient.post()
            .uri(ENROLL_PERSON_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isEqualTo(expectedError.getStatusCode())
            .expectBody()
            .jsonPath("$.statusCode").isEqualTo(expectedError.getStatusCode())
            .jsonPath("$.code").isEqualTo(expectedError.getCode());
    }

    @Test
    void error400WhenValidationFails() {
        EnrollPersonRequestDto invalidRequest = new EnrollPersonRequestDto(
            "",
            "correo-invalido",
            0,
            List.of()
        );

        webTestClient.post()
            .uri(ENROLL_PERSON_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(invalidRequest)
            .exchange()
            .expectStatus().isBadRequest();
    }
}
