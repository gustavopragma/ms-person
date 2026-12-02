package com.onclass.ms_person.application.usecase;

import com.onclass.ms_person.domain.exception.BusinessException;
import com.onclass.ms_person.domain.exception.ErrorCode;
import com.onclass.ms_person.domain.model.Bootcamp;
import com.onclass.ms_person.domain.model.Person;
import com.onclass.ms_person.domain.repository.BootcampRepository;
import com.onclass.ms_person.domain.repository.EnrollmentReportNotification;
import com.onclass.ms_person.domain.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EnrollPersonWithBootcampsUseCaseTest {

    @Mock
    private PersonRepository personRepository;

    @Mock
    private BootcampRepository bootcampRepository;

    @Mock
    private EnrollmentReportNotification enrollmentReportNotification;

    @InjectMocks
    private EnrollPersonWithBootcampsUseCase enrollPersonWithBootcampsUseCase;

    private Person createPerson;
    private Person savedPerson;

    @BeforeEach
    void setUp() {
        createPerson = new Person(null, "Gustavo Pinto", "gustavo@gmail.com", 28);
        savedPerson = new Person(1L, "Gustavo Pinto", "gustavo@gmail.com", 28);
    }

    @Test
    void enrollPersonSuccessCreatingNewPerson() {
        List<Long> bootcampIds = List.of(10L, 20L);
        Bootcamp b1 = new Bootcamp(10L, "Java WebFlux", LocalDate.of(2026, 3, 1), 30);
        Bootcamp b2 = new Bootcamp(20L, "Cloud AWS", LocalDate.of(2026, 4, 1), 30);

        when(personRepository.findByEmail(createPerson.getEmail())).thenReturn(Mono.empty());
        when(personRepository.save(createPerson)).thenReturn(Mono.just(savedPerson));
        when(personRepository.findBootcampIdsByPersonId(1L)).thenReturn(Flux.empty());
        when(bootcampRepository.findBootcampsByIds(bootcampIds)).thenReturn(Flux.just(b2, b1));
        when(personRepository.enrollPersonWithBootcamps(1L, bootcampIds)).thenReturn(Mono.empty());
        when(enrollmentReportNotification.notifyPersonEnrolled(savedPerson, bootcampIds)).thenReturn(Mono.empty());

        StepVerifier.create(enrollPersonWithBootcampsUseCase.enroll(createPerson, bootcampIds))
            .expectNext(savedPerson)
            .verifyComplete();

        verify(personRepository).save(createPerson);
        verify(personRepository).enrollPersonWithBootcamps(1L, bootcampIds);
    }

    @Test
    void enrollPersonSuccessWithExistingPerson() {
        List<Long> newBootcampIds = List.of(20L);
        Bootcamp existingBootcamp = new Bootcamp(10L, "Java WebFlux", LocalDate.of(2026, 3, 1), 30);
        Bootcamp newBootcamp = new Bootcamp(20L, "Cloud AWS", LocalDate.of(2026, 4, 1), 30);

        when(personRepository.findByEmail(createPerson.getEmail())).thenReturn(Mono.just(savedPerson));
        when(personRepository.findBootcampIdsByPersonId(1L)).thenReturn(Flux.just(10L));
        when(bootcampRepository.findBootcampsByIds(List.of(10L, 20L))).thenReturn(Flux.just(existingBootcamp, newBootcamp));
        when(personRepository.enrollPersonWithBootcamps(1L, newBootcampIds)).thenReturn(Mono.empty());
        when(enrollmentReportNotification.notifyPersonEnrolled(savedPerson, newBootcampIds)).thenReturn(Mono.empty());

        StepVerifier.create(enrollPersonWithBootcampsUseCase.enroll(createPerson, newBootcampIds))
            .expectNext(savedPerson)
            .verifyComplete();

        verify(personRepository, never()).save(any());
        verify(personRepository).enrollPersonWithBootcamps(1L, newBootcampIds);
    }

    @Test
    void errorWhenDuplicateBootcampIds() {
        List<Long> duplicateIds = List.of(10L, 10L);

        StepVerifier.create(enrollPersonWithBootcampsUseCase.enroll(createPerson, duplicateIds))
            .expectErrorMatches(throwable -> throwable instanceof BusinessException ex
                && ex.getErrorCode().equals(ErrorCode.DUPLICATE_BOOTCAMPS))
            .verify();

        verifyNoInteractions(personRepository, bootcampRepository);
    }

    @Test
    void errorWhenPersonAlreadyEnrollInBootcamp() {
        List<Long> newBootcampIds = List.of(10L, 20L);

        when(personRepository.findByEmail(createPerson.getEmail())).thenReturn(Mono.just(savedPerson));
        when(personRepository.findBootcampIdsByPersonId(1L)).thenReturn(Flux.just(10L));

        StepVerifier.create(enrollPersonWithBootcampsUseCase.enroll(createPerson, newBootcampIds))
            .expectErrorMatches(throwable -> throwable instanceof BusinessException ex
                && ex.getErrorCode().equals(ErrorCode.DUPLICATE_BOOTCAMPS))
            .verify();

        verify(bootcampRepository, never()).findBootcampsByIds(anyList());
        verify(personRepository, never()).enrollPersonWithBootcamps(anyLong(), anyList());
    }

    @Test
    void errorWhenExceedMaxBootcamps() {
        List<Long> newBootcampIds = List.of(40L, 50L, 60L);

        when(personRepository.findByEmail(createPerson.getEmail())).thenReturn(Mono.just(savedPerson));
        when(personRepository.findBootcampIdsByPersonId(1L)).thenReturn(Flux.just(10L, 20L, 30L));

        StepVerifier.create(enrollPersonWithBootcampsUseCase.enroll(createPerson, newBootcampIds))
            .expectErrorMatches(throwable -> throwable instanceof BusinessException ex
                && ex.getErrorCode().equals(ErrorCode.MAX_BOOTCAMPS_EXCEEDED))
            .verify();

        verify(bootcampRepository, never()).findBootcampsByIds(anyList());
        verify(personRepository, never()).enrollPersonWithBootcamps(anyLong(), anyList());
    }

    @Test
    void errorWhenBootcampsDateAreOverlap() {
        List<Long> bootcampIds = List.of(10L, 20L);
        Bootcamp bootcamp1 = new Bootcamp(10L, "Java WebFlux", LocalDate.of(2026, 3, 1), 30);
        Bootcamp bootcamp2 = new Bootcamp(20L, "Cloud AWS", LocalDate.of(2026, 3, 25), 25);

        when(personRepository.findByEmail(createPerson.getEmail())).thenReturn(Mono.just(savedPerson));
        when(personRepository.findBootcampIdsByPersonId(1L)).thenReturn(Flux.empty());
        when(bootcampRepository.findBootcampsByIds(bootcampIds)).thenReturn(Flux.just(bootcamp1, bootcamp2));

        StepVerifier.create(enrollPersonWithBootcampsUseCase.enroll(createPerson, bootcampIds))
            .expectErrorMatches(throwable -> throwable instanceof BusinessException ex
                && ex.getErrorCode().equals(ErrorCode.BOOTCAMP_DATES_OVERLAP))
            .verify();

        verify(personRepository, never()).enrollPersonWithBootcamps(anyLong(), anyList());
    }
}
