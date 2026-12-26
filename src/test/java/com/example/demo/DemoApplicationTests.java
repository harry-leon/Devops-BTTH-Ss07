package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class DemoApplicationTests {

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void testDatabaseConnectionAndCrud() {
        Student saved = studentRepository.save(new Student("DevOps Student"));

        assertThat(saved.getId()).isNotNull();
        assertThat(studentRepository.findById(saved.getId()))
                .isPresent()
                .get()
                .extracting(Student::getName)
                .isEqualTo("DevOps Student");
    }
}
