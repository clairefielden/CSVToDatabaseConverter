package com.velos.controller;

import com.velos.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
public class FileUploadController {

    private final StudentService studentService; //injected by Spring, contains business logic

    @PostMapping(value = "upload", consumes = "multipart/form-data") //POST /api/v1/students/upload

    /**
     * Extracts the segment multipart file with the tag "file"
     * Eg. file = students.csv
     * @return {@link Integer} containing number of records uploaded to the database
     */
    public ResponseEntity<Integer> uploadStudents(@RequestPart("file") MultipartFile file) {
        //Expected request type: Content-Type: multipart/form-data (required for file uploads)
        return ResponseEntity.ok(studentService.uploadStudents(file));
    }
}
