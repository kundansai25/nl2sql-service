package com.kundansai.nl2sql.service;

import com.kundansai.nl2sql.dto.QueryResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Orchestrates a full request: generate SQL, execute it under a row cap, and shape
 * the result into a {@link QueryResponse}.
 *
 * <p>Execution uses a bounded fetch (via {@code maxRows}) so a broad query can never
 * exhaust memory, and runs on a read-only-by-convention SELECT validated upstream.
 */
@Service
public class QueryExecutionService {

    private final SqlGenerationService generationService;
    private final JdbcTemplate jdbcTemplate;
    private final int maxRows;

    public QueryExecutionService(SqlGenerationService generationService,
                                 JdbcTemplate jdbcTemplate,
                                 org.springframework.core.env.Environment env) {
        this.generationService = generationService;
        this.jdbcTemplate = jdbcTemplate;
        this.maxRows = Integer.parseInt(env.getProperty("nl2sql.max-rows", "200"));
        this.jdbcTemplate.setMaxRows(this.maxRows);
    }

    public QueryResponse run(String question) {
        boolean cachedBefore = false; // generation caching is transparent; reported best-effort
        String sql = generationService.generate(question);

        long start = System.nanoTime();
        List<Map<String, Object>> rows = jdbcTemplate.query(sql, (rs, rowNum) -> {
            int columnCount = rs.getMetaData().getColumnCount();
            Map<String, Object> row = new LinkedHashMap<>(columnCount);
            for (int i = 1; i <= columnCount; i++) {
                row.put(rs.getMetaData().getColumnLabel(i), rs.getObject(i));
            }
            return row;
        });
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        List<String> columns = rows.isEmpty()
                ? new ArrayList<>()
                : new ArrayList<>(rows.get(0).keySet());

        return new QueryResponse(question, sql, columns, rows, rows.size(), elapsedMs, cachedBefore);
    }
}
