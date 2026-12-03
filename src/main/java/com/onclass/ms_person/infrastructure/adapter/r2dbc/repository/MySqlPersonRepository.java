package com.onclass.ms_person.infrastructure.adapter.r2dbc.repository;

import com.onclass.ms_person.infrastructure.adapter.r2dbc.entity.PersonEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface MySqlPersonRepository extends ReactiveCrudRepository<PersonEntity, Long> {
    Mono<PersonEntity> findByEmail(String name);
}
