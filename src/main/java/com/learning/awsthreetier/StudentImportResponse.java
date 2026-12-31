
package com.learning.awsthreetier;

import java.util.List;

public record StudentImportResponse(
        int totalRows,
        int successfulImports,
        int failedImports,
        List<String> errors,
        String reportId
) {
}
