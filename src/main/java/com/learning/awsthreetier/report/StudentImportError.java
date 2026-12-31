package com.learning.awsthreetier.report;

public record StudentImportError(
        long rowNumber,
        String email,
        String reason
) {
}