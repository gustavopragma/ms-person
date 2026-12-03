package com.onclass.ms_person.infrastructure.adapter.webclient.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentReportRequestDto {
    private String name;
    private String email;
    private List<Long> bootcampIds;
}
