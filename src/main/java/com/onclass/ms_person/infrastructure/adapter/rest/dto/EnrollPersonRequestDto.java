package com.onclass.ms_person.infrastructure.adapter.rest.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EnrollPersonRequestDto {

    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "email is required")
    @Email(message = "email format incorrect")
    private String email;

    @NotNull(message = "age is required")
    @Min(value = 1, message = "age must be greater tha 0")
    private  Integer age;

    @NotEmpty(message = "bootcampIds is required")
    private List<Long> bootcampIds;
}
