package com.onclass.ms_person.infrastructure.adapter.webclient.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BootcampResponseDto {
    private Long id;
    private String name;
    private LocalDate launchDate;
    private Integer duration;
}
