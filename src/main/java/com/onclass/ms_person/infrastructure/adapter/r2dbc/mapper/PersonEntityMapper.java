package com.onclass.ms_person.infrastructure.adapter.r2dbc.mapper;

import com.onclass.ms_person.domain.model.Person;
import com.onclass.ms_person.infrastructure.adapter.r2dbc.entity.PersonEntity;
import org.springframework.stereotype.Component;

@Component
public class PersonEntityMapper {
    public Person toDomain(PersonEntity personEntity) {
        return new Person(
            personEntity.getId(),
            personEntity.getName(),
            personEntity.getEmail(),
            personEntity.getAge()
        );
    }

    public PersonEntity toEntity(Person person) {
        return new PersonEntity(
            person.getId(),
            person.getName(),
            person.getEmail(),
            person.getAge()
        );
    }
}
