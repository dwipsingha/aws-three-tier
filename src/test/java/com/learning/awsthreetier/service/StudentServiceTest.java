package com.learning.awsthreetier.service;

import com.learning.awsthreetier.Student;
import com.learning.awsthreetier.exception.DuplicateStudentEmailException;
import com.learning.awsthreetier.exception.StudentNotFoundException;
import com.learning.awsthreetier.repository.StudentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentService(studentRepository);
    }

    @Test
    void shouldRejectDuplicateEmailWhenCreatingStudent() {

        Student student = new Student(
                "Duplicate Test",
                "ananya@example.com",
                "Computer Science"
        );

        when(studentRepository.existsByEmailIgnoreCase(
                "ananya@example.com"
        )).thenReturn(true);

        assertThrows(
                DuplicateStudentEmailException.class,
                () -> studentService.createStudent(student)
        );

        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void shouldRejectCaseInsensitiveDuplicateEmailWhenCreatingStudent() {

        Student student = new Student(
                "Duplicate Case Test",
                "ANANYA@EXAMPLE.COM",
                "Computer Science"
        );

        when(studentRepository.existsByEmailIgnoreCase(
                "ANANYA@EXAMPLE.COM"
        )).thenReturn(true);

        assertThrows(
                DuplicateStudentEmailException.class,
                () -> studentService.createStudent(student)
        );

        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void shouldRejectAnotherStudentsEmailDuringUpdate() {

        Student existingStudent = new Student(
                "Ananya Das",
                "ananya@example.com",
                "Cloud Computing and AWS"
        );
        existingStudent.setId(3L);

        Student updatedStudent = new Student(
                "Ananya Das",
                "rahul@example.com",
                "Cloud Computing and AWS"
        );

        when(studentRepository.findById(3L))
                .thenReturn(Optional.of(existingStudent));

        when(studentRepository.existsByEmailIgnoreCaseAndIdNot(
                "rahul@example.com", 3L
        )).thenReturn(true);

        assertThrows(
                DuplicateStudentEmailException.class,
                () -> studentService.updateStudent(3L, updatedStudent)
        );

        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void shouldAllowStudentToKeepOwnEmailDuringUpdate() {

        Student existingStudent = new Student(
                "Ananya Das",
                "ananya@example.com",
                "Cloud Computing and AWS"
        );
        existingStudent.setId(3L);

        Student updatedStudent = new Student(
                "Ananya Das",
                "ananya@example.com",
                "Advanced AWS"
        );

        when(studentRepository.findById(3L))
                .thenReturn(Optional.of(existingStudent));

        when(studentRepository.existsByEmailIgnoreCaseAndIdNot(
                "ananya@example.com", 3L
        )).thenReturn(false);

        when(studentRepository.save(existingStudent))
                .thenReturn(existingStudent);

        Student result = studentService.updateStudent(3L, updatedStudent);

        assertEquals("ananya@example.com", result.getEmail());
        assertEquals("Advanced AWS", result.getCourse());

        verify(studentRepository).save(existingStudent);
    }

    @Test
    void shouldAllowUpdateWithNewUnusedEmail() {

        Student existingStudent = new Student(
                "Ananya Das",
                "ananya@example.com",
                "Cloud Computing and AWS"
        );
        existingStudent.setId(3L);

        Student updatedStudent = new Student(
                "Ananya Das",
                "ananya.new@example.com",
                "Advanced AWS"
        );

        when(studentRepository.findById(3L))
                .thenReturn(Optional.of(existingStudent));

        when(studentRepository.existsByEmailIgnoreCaseAndIdNot(
                "ananya.new@example.com", 3L
        )).thenReturn(false);

        when(studentRepository.save(existingStudent))
                .thenReturn(existingStudent);

        Student result = studentService.updateStudent(3L, updatedStudent);

        assertEquals("ananya.new@example.com", result.getEmail());
        assertEquals("Advanced AWS", result.getCourse());

        verify(studentRepository).save(existingStudent);
    }
}
