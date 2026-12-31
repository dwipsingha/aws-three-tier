
package com.learning.awsthreetier.service;

import com.learning.awsthreetier.StudentImportResponse;
import com.learning.awsthreetier.csv.StudentCsvReader;
import com.learning.awsthreetier.repository.StudentRepository;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentImportServiceTest {

    @Mock
    private StudentRepository studentRepository;

    private StudentImportService studentImportService;

    private Validator validator;

    @BeforeEach
    void setUp() {

        StudentCsvReader studentCsvReader = new StudentCsvReader();

        validator = Validation
                .buildDefaultValidatorFactory()
                .getValidator();

        studentImportService = new StudentImportService(
                studentCsvReader,
                studentRepository,
                validator
        );
    }

    @Test
    void shouldImportValidStudents() throws Exception {

        String csvContent = """
                name,email,course
                Rahul Sharma,rahul@example.com,Java
                Ananya Das,ananya@example.com,AWS
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "students.csv",
                "text/csv",
                csvContent.getBytes(StandardCharsets.UTF_8)
        );

        when(studentRepository.existsByEmailIgnoreCase(anyString()))
                .thenReturn(false);

        StudentImportResponse response =
                studentImportService.importStudents(file);

        assertEquals(2, response.totalRows());
        assertEquals(2, response.successfulImports());
        assertEquals(0, response.failedImports());
        assertTrue(response.errors().isEmpty());

        verify(studentRepository, times(1)).saveAll(anyList());
    }

    @Test
    void shouldRejectInvalidEmail() throws Exception {

        String csvContent = """
                name,email,course
                Rahul Sharma,invalid-email,Java
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "students.csv",
                "text/csv",
                csvContent.getBytes(StandardCharsets.UTF_8)
        );

        StudentImportResponse response =
                studentImportService.importStudents(file);

        assertEquals(1, response.totalRows());
        assertEquals(0, response.successfulImports());
        assertEquals(1, response.failedImports());
        assertFalse(response.errors().isEmpty());

        verify(studentRepository, never()).saveAll(anyList());
    }

    @Test
    void shouldRejectBlankStudentName() throws Exception {

        String csvContent = """
                name,email,course
                ,rahul@example.com,Java
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "students.csv",
                "text/csv",
                csvContent.getBytes(StandardCharsets.UTF_8)
        );

        StudentImportResponse response =
                studentImportService.importStudents(file);

        assertEquals(1, response.totalRows());
        assertEquals(0, response.successfulImports());
        assertEquals(1, response.failedImports());
        assertFalse(response.errors().isEmpty());

        verify(studentRepository, never()).saveAll(anyList());
    }

    @Test
    void shouldRejectDuplicateEmailWithinCsv() throws Exception {

        String csvContent = """
                name,email,course
                Rahul Sharma,rahul@example.com,Java
                Rahul Das,RAHUL@example.com,AWS
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "students.csv",
                "text/csv",
                csvContent.getBytes(StandardCharsets.UTF_8)
        );

        when(studentRepository.existsByEmailIgnoreCase(anyString()))
                .thenReturn(false);

        StudentImportResponse response =
                studentImportService.importStudents(file);

        assertEquals(2, response.totalRows());
        assertEquals(1, response.successfulImports());
        assertEquals(1, response.failedImports());
        assertFalse(response.errors().isEmpty());

        verify(studentRepository, times(1)).saveAll(anyList());
    }

    @Test
    void shouldRejectEmailAlreadyExistingInDatabase() throws Exception {

        String csvContent = """
                name,email,course
                Rahul Sharma,rahul@example.com,Java
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "students.csv",
                "text/csv",
                csvContent.getBytes(StandardCharsets.UTF_8)
        );

        when(studentRepository.existsByEmailIgnoreCase("rahul@example.com"))
                .thenReturn(true);

        StudentImportResponse response =
                studentImportService.importStudents(file);

        assertEquals(1, response.totalRows());
        assertEquals(0, response.successfulImports());
        assertEquals(1, response.failedImports());
        assertFalse(response.errors().isEmpty());

        verify(studentRepository, never()).saveAll(anyList());
    }
}
