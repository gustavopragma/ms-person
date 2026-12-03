package com.onclass.ms_person.infrastructure.adapter.r2dbc.repository;

import com.onclass.ms_person.infrastructure.adapter.r2dbc.entity.BootcampPersonEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface MySqlBootcampPersonRepository extends ReactiveCrudRepository<BootcampPersonEntity, Long> {
    Flux<BootcampPersonEntity> findByPersonId(Long personId);
}
