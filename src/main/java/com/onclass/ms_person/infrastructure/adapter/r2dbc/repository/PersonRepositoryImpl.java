package com.onclass.ms_person.infrastructure.adapter.r2dbc.repository;

import com.onclass.ms_person.domain.model.Person;
import com.onclass.ms_person.domain.repository.PersonRepository;
import com.onclass.ms_person.infrastructure.adapter.r2dbc.entity.BootcampPersonEntity;
import com.onclass.ms_person.infrastructure.adapter.r2dbc.entity.PersonEntity;
import com.onclass.ms_person.infrastructure.adapter.r2dbc.mapper.PersonEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PersonRepositoryImpl implements PersonRepository {

    private final MySqlPersonRepository mySqlPersonRepository;
    private final MySqlBootcampPersonRepository mySqlBootcampPersonRepository;
    private final PersonEntityMapper personEntityMapper;

    @Override
    public Mono<Person> findByEmail(String email) {
        return mySqlPersonRepository.findByEmail(email)
            .map(personEntityMapper::toDomain);
    }

    @Override
    public Mono<Person> save(Person person) {
        PersonEntity personEntity = personEntityMapper.toEntity(person);
        return mySqlPersonRepository.save(personEntity)
            .map(personEntityMapper::toDomain);
    }

    @Override
    public Flux<Long> findBootcampIdsByPersonId(Long personId) {
        return mySqlBootcampPersonRepository.findByPersonId(personId)
            .map(BootcampPersonEntity::getBootcampId);
    }

    @Override
    public Mono<Void> enrollPersonWithBootcamps(Long personId, List<Long> bootcampIds) {
        List<BootcampPersonEntity> relations = bootcampIds.stream()
            .map(bootcampId -> new BootcampPersonEntity(null, personId, bootcampId))
            .toList();

        return mySqlBootcampPersonRepository.saveAll(relations)
            .then();
    }
}
