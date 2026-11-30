package com.onclass.ms_person.domain.repository;

import com.onclass.ms_person.domain.model.Person;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface PersonRepository {
    Mono<Person> findByEmail(String email);
    Mono<Person> save(Person person);
    Flux<Long> findBootcampIdsByPersonId(Long personId);
    Mono<Void> enrollPersonWithBootcamps(Long personId, List<Long> bootcampIds);
}
