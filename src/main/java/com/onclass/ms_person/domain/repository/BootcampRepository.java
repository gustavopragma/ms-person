package com.onclass.ms_person.domain.repository;

import com.onclass.ms_person.domain.model.Bootcamp;
import reactor.core.publisher.Flux;

import java.util.List;

public interface BootcampRepository {
    Flux<Bootcamp> findBootcampsByIds(List<Long> bootcampIds);
}
