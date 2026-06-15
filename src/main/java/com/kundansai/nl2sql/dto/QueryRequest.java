package com.kundansai.nl2sql.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Incoming natural-language query request.
 *
 * @param question the user's natural-language question, e.g. "How many orders were placed last month?"
 */
public record QueryRequest(
        @NotBlank(message = "question must not be blank")
        @Size(max = 1000, message = "question must be at most 1000 characters")
        String question
) {
}
