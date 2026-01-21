package com.velos.service;

import com.opencsv.bean.CsvBindByName;
import com.velos.models.DegreeLevel;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentCsvRepresentation {
    @CsvBindByName(column = "first_name")
    private String firstname;
    @CsvBindByName(column = "last_name")
    private String surname;
    @CsvBindByName(column = "degree_level")
    private DegreeLevel degree;
    @CsvBindByName(column = "age")
    private Integer birthdate;
}
