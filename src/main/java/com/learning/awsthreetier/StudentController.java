
package com.learning.awsthreetier;

import java.io.IOException;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestParam;

import com.learning.awsthreetier.service.StudentService;
import com.learning.awsthreetier.service.StudentImportService;
import com.learning.awsthreetier.report.StudentImportError;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.io.StringWriter;

import com.learning.awsthreetier.dto.StudentPageResponse;
import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final StudentImportService studentImportService;

    public StudentController(
            StudentService studentService,
            StudentImportService studentImportService) {

        this.studentService = studentService;
        this.studentImportService = studentImportService;
    }

    // Create student
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student createStudent(@Valid @RequestBody Student student) {
        return studentService.createStudent(student);
    }

    // Get all students
    @GetMapping
    public StudentPageResponse getAllStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative."
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100."
            );
        }

        if (!List.of("id", "name", "email", "course").contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field. Allowed fields: id, name, email, course."
            );
        }

        if (!List.of("asc", "desc").contains(direction.toLowerCase())) {
            throw new IllegalArgumentException(
                    "Sort direction must be asc or desc."
            );
        }

        Page<Student> studentPage = studentService.getAllStudents(
                page,
                size,
                sortBy,
                direction
        );

        return new StudentPageResponse(
                studentPage.getContent(),
                studentPage.getNumber(),
                studentPage.getSize(),
                studentPage.getTotalElements(),
                studentPage.getTotalPages(),
                studentPage.isFirst(),
                studentPage.isLast()
        );
    }

    // Get student by ID
    @GetMapping("/{id}")
    public Student getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }

    // Update student
    @PutMapping("/{id}")
    public Student updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody Student student) {

        return studentService.updateStudent(id, student);
    }

    // Delete student
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
    }

    // Import students from CSV
    @PostMapping("/import")
    public StudentImportResponse importStudents(
            @RequestParam("file") MultipartFile file) throws IOException {

        return studentImportService.importStudents(file);
    }

    // Download CSV error report
    @GetMapping("/import/errors/{reportId}")
    public ResponseEntity<byte[]> downloadErrorReport(
            @PathVariable String reportId) throws IOException {

        List<StudentImportError> errors =
                studentImportService.getErrorReport(reportId);

        StringWriter writer = new StringWriter();

        try (CSVPrinter csvPrinter = new CSVPrinter(
                writer,
                CSVFormat.DEFAULT.builder()
                        .setHeader("Row Number", "Email", "Reason")
                        .get())) {

            for (StudentImportError error : errors) {
                csvPrinter.printRecord(
                        error.rowNumber(),
                        error.email(),
                        error.reason()
                );
            }
        }

        byte[] csvBytes = writer.toString()
                .getBytes(java.nio.charset.StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"student-import-errors.csv\""
                )
                .contentType(MediaType.parseMediaType("text/csv"))
                .contentLength(csvBytes.length)
                .body(csvBytes);
    }
}
