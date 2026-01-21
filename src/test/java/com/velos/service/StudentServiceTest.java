package com.velos.service;

import com.velos.models.DegreeLevel;
import com.velos.models.Students;
import com.velos.repository.StudentsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentsRepository repository;

    @InjectMocks
    private StudentService studentService;

    @Captor
    private ArgumentCaptor<Set<Students>> studentsCaptor;

    @Test
    void uploadStudents_parsesAndPersists() {
        String csv = "first_name,last_name,age,degree_level\n"
                + "Alice,Smith,21,UNDERGRAD\n"
                + "Bob,Jones,30,GRAD\n";
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "students.csv",
                "text/csv",
                csv.getBytes(StandardCharsets.UTF_8)
        );

        Integer count = studentService.uploadStudents(file);

        assertThat(count).isEqualTo(2);
        verify(repository, times(1)).saveAll(studentsCaptor.capture());
        Set<Students> students = studentsCaptor.getValue();
        assertThat(students).hasSize(2);
        assertThat(students).anySatisfy(student -> {
            assertThat(student.getFirstName()).isEqualTo("Alice");
            assertThat(student.getLastName()).isEqualTo("Smith");
            assertThat(student.getAge()).isEqualTo(21);
            assertThat(student.getDegreeLevel()).isEqualTo(DegreeLevel.UNDERGRAD);
        });
        assertThat(students).anySatisfy(student -> {
            assertThat(student.getFirstName()).isEqualTo("Bob");
            assertThat(student.getLastName()).isEqualTo("Jones");
            assertThat(student.getAge()).isEqualTo(30);
            assertThat(student.getDegreeLevel()).isEqualTo(DegreeLevel.GRAD);
        });
    }

    @Test
    void uploadStudents_throwsRuntimeExceptionOnReadFailure() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getInputStream()).thenThrow(new IOException("boom"));

        assertThatThrownBy(() -> studentService.uploadStudents(file))
                .isInstanceOf(RuntimeException.class)
                .hasCauseInstanceOf(IOException.class);
    }
}
