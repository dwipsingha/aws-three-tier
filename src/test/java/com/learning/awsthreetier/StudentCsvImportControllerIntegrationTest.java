
package com.learning.awsthreetier;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import com.learning.awsthreetier.repository.StudentRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class StudentCsvImportControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    // Test 1: Upload a valid CSV file
    @Test
    void shouldImportValidCsvFile() throws Exception {

        String csv = """
                name,email,course
                Arjun Das,arjun.csv@example.com,Java
                Meera Roy,meera.csv@example.com,AWS
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "students.csv",
                "text/csv",
                csv.getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/students/import").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRows").value(2))
                .andExpect(jsonPath("$.successfulImports").value(2))
                .andExpect(jsonPath("$.failedImports").value(0))
                .andExpect(jsonPath("$.reportId").doesNotExist());
    }

    // Test 2: Reject a CSV file with invalid headers
    @Test
    void shouldRejectCsvWithInvalidHeaders() throws Exception {

        String csv = """
                student_name,email,course
                Arjun Das,arjun.invalid@example.com,Java
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "invalid-headers.csv",
                "text/csv",
                csv.getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/students/import").file(file))
                .andExpect(status().isBadRequest());
    }

    // Test 3: Detect duplicate emails within the uploaded CSV
    @Test
    void shouldDetectDuplicateEmailsWithinCsv() throws Exception {

        String csv = """
                name,email,course
                Arjun Das,duplicate.csv@example.com,Java
                Meera Roy,duplicate.csv@example.com,AWS
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "duplicate-emails.csv",
                "text/csv",
                csv.getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/students/import").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRows").value(2))
                .andExpect(jsonPath("$.successfulImports").value(1))
                .andExpect(jsonPath("$.failedImports").value(1))
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.reportId").exists());
    }

    // Test 4: Detect an email that already exists in the database
    @Test
    void shouldRejectEmailAlreadyPresentInDatabase() throws Exception {

        Student existingStudent = new Student(
                "Existing Student",
                "existing.csv@example.com",
                "Java"
        );

        studentRepository.saveAndFlush(existingStudent);

        String csv = """
                name,email,course
                New Student,existing.csv@example.com,AWS
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "database-duplicate.csv",
                "text/csv",
                csv.getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/students/import").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRows").value(1))
                .andExpect(jsonPath("$.successfulImports").value(0))
                .andExpect(jsonPath("$.failedImports").value(1))
                .andExpect(jsonPath("$.reportId").exists());
    }

    // Test 5: Download the generated CSV error report
    @Test
    void shouldDownloadCsvErrorReport() throws Exception {

        String csv = """
                name,email,course
                Arjun Das,report.csv@example.com,Java
                Meera Roy,report.csv@example.com,AWS
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "error-report.csv",
                "text/csv",
                csv.getBytes(StandardCharsets.UTF_8)
        );

        MvcResult importResult = mockMvc.perform(
                        multipart("/api/students/import").file(file)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.failedImports").value(1))
                .andReturn();

        String response = importResult.getResponse().getContentAsString();

        String reportId = com.jayway.jsonpath.JsonPath
                .read(response, "$.reportId");

        MvcResult reportResult = mockMvc.perform(
                        get("/api/students/import/errors/{reportId}", reportId)
                )
                .andExpect(status().isOk())
                .andReturn();

        String reportContent = reportResult.getResponse().getContentAsString();

        assertTrue(reportContent.contains("Row Number"));
        assertTrue(reportContent.contains("Email"));
        assertTrue(reportContent.contains("Reason"));
        assertTrue(reportContent.contains("report.csv@example.com"));
    }
}
