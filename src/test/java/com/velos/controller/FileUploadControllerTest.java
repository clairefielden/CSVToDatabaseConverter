package com.velos.controller;

import com.velos.service.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileUploadControllerTest {

    @Mock
    private StudentService studentService;

    @InjectMocks
    private FileUploadController controller;

    @Test
    void uploadStudents_returnsCount() {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "students.csv",
                "text/csv",
                "first_name,last_name,age,degree_level\nAlice,Smith,21,UNDERGRAD\n"
                        .getBytes(StandardCharsets.UTF_8)
        );

        when(studentService.uploadStudents(any())).thenReturn(1);

        ResponseEntity<Integer> response = controller.uploadStudents(file);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody());

        verify(studentService, times(1)).uploadStudents(file);
    }
}