
package com.learning.awsthreetier.service;

import com.learning.awsthreetier.Student;
import com.learning.awsthreetier.StudentImportResponse;
import com.learning.awsthreetier.csv.StudentCsvData;
import com.learning.awsthreetier.csv.StudentCsvReader;
import com.learning.awsthreetier.repository.StudentRepository;
import com.learning.awsthreetier.report.StudentImportError;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class StudentImportService {

    private final StudentCsvReader studentCsvReader;
    private final StudentRepository studentRepository;
    private final Validator validator;

    // Temporary storage for downloadable error reports
    private final Map<String, List<StudentImportError>> errorReports =
            new ConcurrentHashMap<>();

    public StudentImportService(
            StudentCsvReader studentCsvReader,
            StudentRepository studentRepository,
            Validator validator) {

        this.studentCsvReader = studentCsvReader;
        this.studentRepository = studentRepository;
        this.validator = validator;
    }

    @Transactional
    public StudentImportResponse importStudents(MultipartFile file)
            throws IOException {

        // Check whether uploaded file is empty
        if (file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Uploaded CSV file is empty."
            );
        }

        // Read CSV file
        StudentCsvData csvData = studentCsvReader.read(file);

        // Map normalized headers to their original names
        Map<String, String> headerNames = new HashMap<>();

        for (String header : csvData.headers()) {
            headerNames.put(
                    header.trim().toLowerCase(Locale.ROOT),
                    header
            );
        }

        // Define required CSV columns
        Set<String> requiredHeaders = Set.of(
                "name", "email", "course"
        );

        // Check required headers
        if (!headerNames.keySet().containsAll(requiredHeaders)) {
            throw new IllegalArgumentException(
                    "CSV file must contain the following headers: name, email, course"
            );
        }

        // Get student records
        List<CSVRecord> records = csvData.records();

        // Check whether CSV contains student records
        if (records.isEmpty()) {
            throw new IllegalArgumentException(
                    "CSV file does not contain any student records."
            );
        }

        // Prepare lists for valid students and errors
        List<Student> validStudents = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        List<StudentImportError> importErrors = new ArrayList<>();

        // Track emails already encountered in this CSV
        Set<String> seenEmails = new HashSet<>();

        // Process each CSV record
        for (CSVRecord record : records) {

            // CSV header is considered row 1
            long rowNumber = record.getRecordNumber() + 1;

            // Extract and normalize values
            String name = record.get(headerNames.get("name")).trim();

            String email = record.get(headerNames.get("email"))
                    .trim()
                    .toLowerCase(Locale.ROOT);

            String course = record.get(headerNames.get("course")).trim();

            // Create Student object
            Student student = new Student(name, email, course);

            // Validate Student object
            Set<ConstraintViolation<Student>> violations =
                    validator.validate(student);

            if (!violations.isEmpty()) {

                violations.stream()
                        .sorted(Comparator.comparing(
                                violation ->
                                        violation.getPropertyPath().toString()
                        ))
                        .forEach(violation -> {

                            String reason = violation.getPropertyPath()
                                    + " - "
                                    + violation.getMessage();

                            errors.add(
                                    "Row " + rowNumber + ": " + reason
                            );

                            importErrors.add(
                                    new StudentImportError(
                                            rowNumber,
                                            email,
                                            reason
                                    )
                            );
                        });

                continue;
            }

            // Check duplicate email within the CSV
            if (!seenEmails.add(email)) {

                String reason =
                        "Duplicate email found in the CSV - " + email;

                errors.add(
                        "Row " + rowNumber + ": " + reason
                );

                importErrors.add(
                        new StudentImportError(
                                rowNumber,
                                email,
                                reason
                        )
                );

                continue;
            }

            // Check duplicate email in the database
            if (studentRepository.existsByEmailIgnoreCase(email)) {

                String reason =
                        "Email already exists in the database - " + email;

                errors.add(
                        "Row " + rowNumber + ": " + reason
                );

                importErrors.add(
                        new StudentImportError(
                                rowNumber,
                                email,
                                reason
                        )
                );

                continue;
            }

            // Add valid student for bulk insertion
            validStudents.add(student);
        }

        // Save all valid students together
        if (!validStudents.isEmpty()) {
            studentRepository.saveAll(validStudents);
        }

        // Calculate import summary
        int totalRows = records.size();
        int successfulImports = validStudents.size();
        int failedImports = totalRows - successfulImports;

        // Generate and store error report when failures exist
        String reportId = null;

        if (!importErrors.isEmpty()) {

            reportId = UUID.randomUUID().toString();

            errorReports.put(
                    reportId,
                    List.copyOf(importErrors)
            );
        }

        // Return import summary
        return new StudentImportResponse(
                totalRows,
                successfulImports,
                failedImports,
                errors,
                reportId
        );
    }
    public List<StudentImportError> getErrorReport(String reportId) {

        List<StudentImportError> report = errorReports.get(reportId);

        if (report == null) {
            throw new IllegalArgumentException(
                    "Error report not found or expired."
            );
        }

        return report;
    }
}
