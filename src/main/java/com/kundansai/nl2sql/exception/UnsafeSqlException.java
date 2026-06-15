package com.kundansai.nl2sql.exception;

/**
 * Raised when generated SQL fails the read-only safety checks.
 */
public class UnsafeSqlException extends RuntimeException {
    public UnsafeSqlException(String message) {
        super(message);
    }
}
