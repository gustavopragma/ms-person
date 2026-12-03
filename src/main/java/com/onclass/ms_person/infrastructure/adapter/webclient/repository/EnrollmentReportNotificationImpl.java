package com.onclass.ms_person.infrastructure.adapter.webclient.repository;

import com.onclass.ms_person.domain.model.Person;
import com.onclass.ms_person.domain.repository.EnrollmentReportNotification;
import com.onclass.ms_person.infrastructure.adapter.webclient.dto.EnrollmentReportRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class EnrollmentReportNotificationImpl implements EnrollmentReportNotification {

    private static final String ERROR_SENDING_REPORT = "Failed to notify enrolled person {}: {}";
    private static final String NOTIFY_PERSON_ENROLL_PATH = "/api/v1/reports/enrollments";

    private final WebClient reportWebClient;

    @Override
    public Mono<Void> notifyPersonEnrolled(Person person, List<Long> bootcampIds) {
        EnrollmentReportRequestDto enrollmentReportRequestDto = new EnrollmentReportRequestDto(
            person.getName(),
            person.getEmail(),
            bootcampIds
        );

        return reportWebClient.post()
            .uri(NOTIFY_PERSON_ENROLL_PATH)
            .bodyValue(enrollmentReportRequestDto)
            .retrieve()
            .toBodilessEntity()
            .doOnError(error ->
                log.error(ERROR_SENDING_REPORT, person.getEmail(), error.getMessage()))
            .onErrorResume(error -> Mono.empty())
            .then();
    }
}
