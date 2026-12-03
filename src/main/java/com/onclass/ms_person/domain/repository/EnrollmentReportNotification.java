package com.onclass.ms_person.domain.repository;

import com.onclass.ms_person.domain.model.Person;
import reactor.core.publisher.Mono;

import java.util.List;

public interface EnrollmentReportNotification {
    Mono<Void> notifyPersonEnrolled(Person person, List<Long> bootcampIds);
}
