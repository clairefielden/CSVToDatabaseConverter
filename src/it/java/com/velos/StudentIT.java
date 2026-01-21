package com.velos;

import com.velos.repository.StudentsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("it")
class StudentIT {

    @LocalServerPort
    private int port;
    private RestClient restClient;
    @Autowired
    private StudentsRepository studentsRepository;

    @Bean
    RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @BeforeEach
    void setUp() {
        restClient = restClientBuilder().baseUrl("http://localhost:" + port)
                .build();
        studentsRepository.deleteAll();
    }

    @Test
    void uploadStudents_persistsRowsAndReturnsCount() {
        String csv = "first_name,last_name,age,degree_level\n"
                + "Alice,Smith,21,UNDERGRAD\n"
                + "Bob,Jones,30,GRAD\n";

        MultipartBodyBuilder bodyBuilder = new MultipartBodyBuilder();
        bodyBuilder.part("file", new ByteArrayResource(csv.getBytes(StandardCharsets.UTF_8)) {
            @Override
            public String getFilename() {
                return "students.csv";
            }
        });

        Integer response = restClient.post()
                .uri("/api/v1/students/upload")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(bodyBuilder.build())
                .retrieve()
                .body(Integer.class);

        assertThat(response).isEqualTo(2);
        assertThat(studentsRepository.count()).isEqualTo(2);
    }
}
