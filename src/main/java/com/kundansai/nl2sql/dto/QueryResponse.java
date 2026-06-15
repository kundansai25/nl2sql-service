package com.kundansai.nl2sql.dto;

import java.util.List;
import java.util.Map;

/**
 * Result of a natural-language query.
 *
 * @param question      the original question
 * @param generatedSql  the SQL the service produced and executed
 * @param columns       ordered column names of the result set
 * @param rows          result rows, each a column-name to value map
 * @param rowCount      number of rows returned
 * @param executionMs   wall-clock execution time of the SQL in milliseconds
 * @param cached        whether the generated SQL was served from cache
 */
public record QueryResponse(
        String question,
        String generatedSql,
        List<String> columns,
        List<Map<String, Object>> rows,
        int rowCount,
        long executionMs,
        boolean cached
) {
}
