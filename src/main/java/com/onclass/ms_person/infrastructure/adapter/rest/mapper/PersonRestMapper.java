package com.onclass.ms_person.infrastructure.adapter.rest.mapper;

import com.onclass.ms_person.domain.model.Person;
import com.onclass.ms_person.infrastructure.adapter.rest.dto.EnrollPersonRequestDto;
import org.springframework.stereotype.Component;

@Component
public class PersonRestMapper {

    public Person toDomain(EnrollPersonRequestDto enrollPersonRequestDto) {
        return new Person(
            null,
            enrollPersonRequestDto.getName(),
            enrollPersonRequestDto.getEmail(),
            enrollPersonRequestDto.getAge()
        );
    }
}
