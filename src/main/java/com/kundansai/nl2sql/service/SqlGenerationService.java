package com.kundansai.nl2sql.service;

import com.kundansai.nl2sql.llm.LlmClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Turns a natural-language question into a validated, read-only SQL statement.
 *
 * <p>Generation results are cached by question text: identical questions reuse the
 * previously generated SQL, avoiding a redundant (and billable) LLM round-trip. This
 * mirrors the caching strategy used in production at scale to cut external-call volume.
 */
@Service
public class SqlGenerationService {

    private final LlmClient llmClient;
    private final SchemaService schemaService;
    private final SqlValidationService validationService;

    public SqlGenerationService(LlmClient llmClient,
                                SchemaService schemaService,
                                SqlValidationService validationService) {
        this.llmClient = llmClient;
        this.schemaService = schemaService;
        this.validationService = validationService;
    }

    /**
     * Generate validated SQL for a question.
     *
     * @param question natural-language question
     * @return safe single-statement SELECT SQL
     */
    @Cacheable(value = "sqlGeneration", key = "#question.toLowerCase().trim()")
    public String generate(String question) {
        String schema = schemaService.describeSchema();
        String systemPrompt = buildSystemPrompt(schema);
        String raw = llmClient.generateSql(systemPrompt, question);
        return validationService.validate(raw);
    }

    private String buildSystemPrompt(String schema) {
        return """
               You are a SQL generation assistant. Convert the user's question into a single
               ANSI-SQL SELECT statement that runs against the schema below.

               Rules:
               - Output ONLY the SQL statement, with no prose, explanation, or Markdown fences.
               - Produce exactly one read-only SELECT statement.
               - Never use INSERT, UPDATE, DELETE, DROP, ALTER, CREATE, or any DDL/DML.
               - Prefer explicit column lists over SELECT *.
               - Add a LIMIT when the question implies a small result set.

               Schema:
               %s
               """.formatted(schema);
    }
}
