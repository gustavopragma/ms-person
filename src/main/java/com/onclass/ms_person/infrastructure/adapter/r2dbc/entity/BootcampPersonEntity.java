package com.onclass.ms_person.infrastructure.adapter.r2dbc.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("bootcamp_persons")
public class BootcampPersonEntity {
    @Id
    private Long id;

    @Column("id_person")
    private Long personId;

    @Column("id_bootcamp")
    private Long bootcampId;

}
