
package com.learning.awsthreetier;

import com.learning.awsthreetier.repository.StudentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class StudentPaginationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void setUp() {
        studentRepository.saveAndFlush(
                new Student("Zoya Das", "zoya.page@example.com", "Java"));

        studentRepository.saveAndFlush(
                new Student("Amit Roy", "amit.page@example.com", "AWS"));

        studentRepository.saveAndFlush(
                new Student("Meera Das", "meera.page@example.com", "Python"));
    }

    // Test 1: Verify default pagination
    @Test
    void shouldReturnStudentsWithDefaultPagination() throws Exception {

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(3));
    }

    // Test 2: Verify custom page size
    @Test
    void shouldReturnStudentsWithCustomPageSize() throws Exception {

        mockMvc.perform(get("/api/students")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    // Test 3: Verify ascending sorting by name
    @Test
    void shouldSortStudentsByNameAscending() throws Exception {

        mockMvc.perform(get("/api/students")
                        .param("sortBy", "name")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Amit Roy"))
                .andExpect(jsonPath("$.content[1].name").value("Meera Das"))
                .andExpect(jsonPath("$.content[2].name").value("Zoya Das"));
    }

    // Test 4: Verify descending sorting by name
    @Test
    void shouldSortStudentsByNameDescending() throws Exception {

        mockMvc.perform(get("/api/students")
                        .param("sortBy", "name")
                        .param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Zoya Das"))
                .andExpect(jsonPath("$.content[1].name").value("Meera Das"))
                .andExpect(jsonPath("$.content[2].name").value("Amit Roy"));
    }

    // Test 5: Verify invalid pagination and sorting parameters
    @Test
    void shouldRejectInvalidPaginationAndSortingParameters() throws Exception {

        // Negative page number
        mockMvc.perform(get("/api/students")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());

        // Page size exceeds maximum
        mockMvc.perform(get("/api/students")
                        .param("size", "101"))
                .andExpect(status().isBadRequest());

        // Invalid sorting field
        mockMvc.perform(get("/api/students")
                        .param("sortBy", "invalidField"))
                .andExpect(status().isBadRequest());

        // Invalid sorting direction
        mockMvc.perform(get("/api/students")
                        .param("direction", "random"))
                .andExpect(status().isBadRequest());
    }
}
