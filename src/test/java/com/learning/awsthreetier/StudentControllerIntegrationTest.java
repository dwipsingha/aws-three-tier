
package com.learning.awsthreetier;

import com.learning.awsthreetier.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void shouldCreateStudent() throws Exception {
        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Integration Test",
                        "email": "integration@example.com",
                        "course": "AWS"
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Integration Test"))
                .andExpect(jsonPath("$.email").value("integration@example.com"));
    }

    @Test
    void shouldRejectDuplicateEmail() throws Exception {
        studentRepository.saveAndFlush(
                new Student("Existing Student", "duplicate@example.com", "Java"));

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Another Student",
                        "email": "duplicate@example.com",
                        "course": "Python"
                    }
                    """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldRejectInvalidStudent() throws Exception {
        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "",
                        "email": "invalid-email",
                        "course": "Java"
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetExistingStudent() throws Exception {
        Student student = studentRepository.saveAndFlush(
                new Student("Existing Student", "existing@example.com", "Java"));

        mockMvc.perform(get("/api/students/" + student.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Existing Student"))
                .andExpect(jsonPath("$.email").value("existing@example.com"));
    }

    @Test
    void shouldReturn404ForMissingStudent() throws Exception {
        mockMvc.perform(get("/api/students/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateStudent() throws Exception {
        Student student = studentRepository.saveAndFlush(
                new Student("Old Name", "old@example.com", "Java"));

        mockMvc.perform(put("/api/students/" + student.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Updated Name",
                        "email": "updated@example.com",
                        "course": "AWS"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.email").value("updated@example.com"));
    }

    @Test
    void shouldDeleteStudent() throws Exception {
        Student student = studentRepository.saveAndFlush(
                new Student("Delete Test", "delete@example.com", "Java"));

        mockMvc.perform(delete("/api/students/" + student.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectBlankName() throws Exception {
        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "",
                        "email": "blankname@example.com",
                        "course": "Java"
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages.name").exists());
    }

    @Test
    void shouldRejectBlankEmail() throws Exception {
        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Test Student",
                        "email": "",
                        "course": "Java"
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages.email").exists());
    }

    @Test
    void shouldRejectBlankCourse() throws Exception {
        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Test Student",
                        "email": "blankcourse@example.com",
                        "course": ""
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages.course").exists());
    }

    @Test
    void shouldRejectInvalidEmailFormat() throws Exception {
        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Test Student",
                        "email": "invalid-email",
                        "course": "Java"
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages.email").exists());
    }

    @Test
    void shouldRejectNameLongerThan100Characters() throws Exception {
        String longName = "A".repeat(101);

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "%s",
                        "email": "longname@example.com",
                        "course": "Java"
                    }
                    """.formatted(longName)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages.name").exists());
    }

    @Test
    void shouldRejectCourseLongerThan100Characters() throws Exception {
        String longCourse = "A".repeat(101);

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Test Student",
                        "email": "longcourse@example.com",
                        "course": "%s"
                    }
                    """.formatted(longCourse)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages.course").exists());
    }

    @Test
    void shouldAcceptNameAndCourseOfExactly100Characters() throws Exception {
        String name = "A".repeat(100);
        String course = "B".repeat(100);

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "%s",
                        "email": "boundary@example.com",
                        "course": "%s"
                    }
                    """.formatted(name, course)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(name))
                .andExpect(jsonPath("$.course").value(course));
    }

}
