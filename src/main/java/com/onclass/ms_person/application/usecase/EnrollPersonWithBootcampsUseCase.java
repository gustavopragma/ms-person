package com.onclass.ms_person.application.usecase;

import com.onclass.ms_person.domain.exception.BusinessException;
import com.onclass.ms_person.domain.exception.ErrorCode;
import com.onclass.ms_person.domain.model.Bootcamp;
import com.onclass.ms_person.domain.model.Person;
import com.onclass.ms_person.domain.repository.BootcampRepository;
import com.onclass.ms_person.domain.repository.EnrollmentReportNotification;
import com.onclass.ms_person.domain.repository.PersonRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.*;

public class EnrollPersonWithBootcampsUseCase {
    private static final int MAX_BOOTCAMPS = 5;

    private final PersonRepository personRepository;
    private final BootcampRepository bootcampRepository;
    private final EnrollmentReportNotification enrollmentReportNotification;

    public EnrollPersonWithBootcampsUseCase(
        PersonRepository personRepository,
        BootcampRepository bootcampRepository,
        EnrollmentReportNotification enrollmentReportNotification
    ) {
        this.personRepository = personRepository;
        this.bootcampRepository = bootcampRepository;
        this.enrollmentReportNotification = enrollmentReportNotification;
    }

    public Mono<Person> enroll(Person person, List<Long> bootcampIds) {
        Set<Long> newBootcampIds = new HashSet<>(bootcampIds);
        if (newBootcampIds.size() != bootcampIds.size()) {
            return Mono.error(new BusinessException(ErrorCode.DUPLICATE_BOOTCAMPS));
        }

        return getOrCreatePerson(person)
            .flatMap(savedPerson -> validateRules(savedPerson, bootcampIds)
                .then(Mono.defer(() -> personRepository.enrollPersonWithBootcamps(savedPerson.getId(), bootcampIds)))
                .thenReturn(savedPerson)
            )
            .doOnSuccess(savedPerson ->
                enrollmentReportNotification.notifyPersonEnrolled(savedPerson, bootcampIds).subscribe());
    }

    private Mono<Person> getOrCreatePerson(Person person) {
        return personRepository.findByEmail(person.getEmail())
            .switchIfEmpty(Mono.defer(() -> personRepository.save(person)));
    }

    private Mono<Void> validateRules(Person person, List<Long> newBootcampIds) {
        return personRepository.findBootcampIdsByPersonId(person.getId())
            .collectList()
            .flatMap(currentBootcampIds -> {
                boolean alreadyEnrolled = newBootcampIds.stream().anyMatch(currentBootcampIds::contains);
                if (alreadyEnrolled) {
                    return Mono.error(new BusinessException(ErrorCode.DUPLICATE_BOOTCAMPS));
                }
                if (currentBootcampIds.size() + newBootcampIds.size() > MAX_BOOTCAMPS) {
                    return Mono.error(new BusinessException(ErrorCode.MAX_BOOTCAMPS_EXCEEDED));
                }

                List<Long> allBootcampIds = new ArrayList<>(currentBootcampIds);
                allBootcampIds.addAll(newBootcampIds);

                return hasNoDateOverlap(allBootcampIds);
            });
    }

    private Mono<Void> hasNoDateOverlap(List<Long> bootcampIds) {
        return bootcampRepository.findBootcampsByIds(bootcampIds)
            .collectList()
            .flatMapMany(bootcamps -> {
                if (bootcamps.size() != bootcampIds.size()) {
                    return Flux.error(new BusinessException(ErrorCode.BOOTCAMP_NOT_FOUND));
                }
                return Flux.fromIterable(bootcamps);
            })
            .sort(Comparator.comparing(Bootcamp::getLaunchDate))
            .buffer(2, 1)
            .flatMap(pair -> {
                if (pair.size() == 2) {
                    LocalDate currentEnd = pair.get(0).getEndDate();
                    LocalDate nextStart = pair.get(1).getLaunchDate();

                    if (!currentEnd.isBefore(nextStart)) {
                        return Mono.error(new BusinessException(ErrorCode.BOOTCAMP_DATES_OVERLAP));
                    }
                }
                return Mono.just(pair);
            })
            .then();
    }
}
