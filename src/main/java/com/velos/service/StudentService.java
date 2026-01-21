package com.velos.service;

import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.HeaderColumnNameTranslateMappingStrategy;
import com.velos.models.Students;
import com.velos.repository.StudentsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentsRepository repository;

    public Integer uploadStudents(MultipartFile file) {
        Set<Students> students = parseCsv(file); //received file uploaded via REST point
        repository.saveAll(students); //parse csv into student entities & persists in DB
        return students.size();
    }

    private Set<Students> parseCsv(MultipartFile file) {
        try (Reader reader = new BufferedReader(new InputStreamReader(
                file.getInputStream()))) //reads the uploaded file with try-with-resources, preventing memory leaks
        {
            //support multiple CSV header variants
            Map<String, String> columnMapping = new HashMap<>();
            columnMapping.put("firstname", "firstname");
            columnMapping.put("first_name", "firstname");
            columnMapping.put("lastname", "surname");
            columnMapping.put("last_name", "surname");
            columnMapping.put("age", "birthdate");
            columnMapping.put("degree_level", "degree");

            HeaderColumnNameTranslateMappingStrategy<StudentCsvRepresentation> strategy =
                    new HeaderColumnNameTranslateMappingStrategy<>();
            strategy.setType(StudentCsvRepresentation.class);
            strategy.setColumnMapping(columnMapping);
            //configure how the CSV is parsed into java objects
            CsvToBean<StudentCsvRepresentation> csvToBean = new CsvToBeanBuilder<StudentCsvRepresentation>(
                    reader).withMappingStrategy(strategy)
                    .withIgnoreEmptyLine(true)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();
            //parse = iterate row by row, create new bean instance per row
            return csvToBean.parse()
                    .stream()
                    .map(csvLine ->
                            Students.builder()
                                    .firstName(csvLine.getFirstname())
                                    .lastName(csvLine.getSurname())
                                    .age(csvLine.getBirthdate())
                                    .degreeLevel(csvLine.getDegree())
                                    .build())
                    .collect(Collectors.toSet());
        } catch (IOException e) {
            //Error will propogate to Controller & Be handled there with @RestControllerAdvice
            throw new RuntimeException(e);
        }
    }
}
