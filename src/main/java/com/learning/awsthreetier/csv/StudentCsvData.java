
package com.learning.awsthreetier.csv;

import org.apache.commons.csv.CSVRecord;

import java.util.List;
import java.util.Set;

public record StudentCsvData(
        Set<String> headers,
        List<CSVRecord> records
) {
}
