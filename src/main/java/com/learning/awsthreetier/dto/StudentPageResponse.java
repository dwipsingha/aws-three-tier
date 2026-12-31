
package com.learning.awsthreetier.dto;

import java.util.List;

import com.learning.awsthreetier.Student;

public record StudentPageResponse(
        List<Student> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}
