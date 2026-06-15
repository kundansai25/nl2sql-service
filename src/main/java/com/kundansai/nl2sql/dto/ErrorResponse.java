package com.kundansai.nl2sql.dto;

import java.time.Instant;

/**
 * Standard error envelope returned for 4xx/5xx responses.
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message
) {
    public static ErrorResponse of(int status, String error, String message) {
        return new ErrorResponse(Instant.now(), status, error, message);
    }
}
