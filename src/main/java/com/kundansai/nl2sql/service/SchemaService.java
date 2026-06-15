package com.kundansai.nl2sql.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads table and column metadata from the live datasource and renders it as a
 * compact text description that is embedded into the LLM system prompt.
 *
 * <p>The rendered schema is cached (see {@code schema} cache) because it changes
 * rarely but is needed on every request — exactly the read-heavy, low-churn access
 * pattern Caffeine is well suited for.
 */
@Service
public class SchemaService {

    private final DataSource dataSource;

    public SchemaService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Render the schema as {@code table(col type, col type, ...)} lines.
     */
    @Cacheable("schema")
    public String describeSchema() {
        Map<String, List<String>> tables = new LinkedHashMap<>();

        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            try (ResultSet rs = meta.getTables(conn.getCatalog(), null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    String table = rs.getString("TABLE_NAME");
                    if (isSystemTable(table)) {
                        continue;
                    }
                    tables.put(table.toLowerCase(), new ArrayList<>());
                }
            }

            for (String table : tables.keySet()) {
                try (ResultSet cols = meta.getColumns(conn.getCatalog(), null, table.toUpperCase(), "%")) {
                    while (cols.next()) {
                        String col = cols.getString("COLUMN_NAME").toLowerCase();
                        String type = cols.getString("TYPE_NAME").toLowerCase();
                        tables.get(table).add(col + " " + type);
                    }
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to introspect schema: " + e.getMessage(), e);
        }

        StringBuilder sb = new StringBuilder();
        tables.forEach((table, columns) ->
                sb.append(table)
                  .append("(")
                  .append(String.join(", ", columns))
                  .append(")\n"));
        return sb.toString().trim();
    }

    private boolean isSystemTable(String name) {
        String n = name.toUpperCase();
        return n.startsWith("INFORMATION_SCHEMA") || n.startsWith("SYS") || n.contains("CONSTANT");
    }
}
