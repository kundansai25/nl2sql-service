package com.kundansai.nl2sql.llm;

/**
 * Abstraction over a large-language-model provider used for SQL generation.
 *
 * <p>Implementations are selected at runtime via the {@code nl2sql.llm.provider}
 * property, allowing the service to swap providers (or run fully offline with a
 * deterministic stub) without touching business logic.
 */
public interface LlmClient {

    /**
     * Generate a single SQL statement for the given prompt.
     *
     * @param systemPrompt instructions describing the schema and constraints
     * @param userQuestion the natural-language question
     * @return raw model output, expected to be a single SQL statement
     */
    String generateSql(String systemPrompt, String userQuestion);
}
