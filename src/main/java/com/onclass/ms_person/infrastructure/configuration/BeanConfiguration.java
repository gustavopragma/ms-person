package com.onclass.ms_person.infrastructure.configuration;

import com.onclass.ms_person.application.usecase.EnrollPersonWithBootcampsUseCase;
import com.onclass.ms_person.domain.repository.BootcampRepository;
import com.onclass.ms_person.domain.repository.EnrollmentReportNotification;
import com.onclass.ms_person.domain.repository.PersonRepository;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public EnrollPersonWithBootcampsUseCase enrollPersonWithBootcampsUseCase(
        PersonRepository personRepository,
        BootcampRepository bootcampRepository,
        EnrollmentReportNotification enrollmentReportNotification
    ) {
        return new EnrollPersonWithBootcampsUseCase(
            personRepository,
            bootcampRepository,
            enrollmentReportNotification
        );
    }

    @Bean
    public WebProperties.Resources resources() {
        return new WebProperties.Resources();
    }
}
