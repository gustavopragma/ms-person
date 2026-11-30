package com.onclass.ms_person.infrastructure.adapter.webclient.mapper;

import com.onclass.ms_person.domain.model.Bootcamp;
import com.onclass.ms_person.infrastructure.adapter.webclient.dto.BootcampResponseDto;
import org.springframework.stereotype.Component;

@Component
public class BootcampResponseDtoMapper {
    public Bootcamp toDomain(BootcampResponseDto bootcampResponseDto) {
        return new Bootcamp(
            bootcampResponseDto.getId(),
            bootcampResponseDto.getName(),
            bootcampResponseDto.getLaunchDate(),
            bootcampResponseDto.getDuration()
        );
    }
}
