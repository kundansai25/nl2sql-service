package com.kundansai.nl2sql.service;

import com.kundansai.nl2sql.exception.UnsafeSqlException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.Select;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Set;

/**
 * Enforces that generated SQL is safe to execute.
 *
 * <p>An LLM can produce arbitrary text, so its output is treated as untrusted.
 * Two independent layers guard execution:
 * <ol>
 *   <li>A keyword denylist that rejects any data-definition or data-mutation verb.</li>
 *   <li>An AST check via JSqlParser that requires the statement to parse as a single
 *       {@code SELECT}. Anything else (multiple statements, stored-proc calls, DML)
 *       is rejected before it ever reaches the database.</li>
 * </ol>
 */
@Service
public class SqlValidationService {

    private static final Set<String> FORBIDDEN = Set.of(
            "INSERT", "UPDATE", "DELETE", "DROP", "ALTER", "CREATE", "TRUNCATE",
            "GRANT", "REVOKE", "MERGE", "REPLACE", "CALL", "EXEC", "EXECUTE", "ATTACH"
    );

    /**
     * Validate and normalise a candidate SQL string.
     *
     * @param sql raw model output
     * @return the trimmed, single-statement SQL safe to execute
     * @throws UnsafeSqlException if the statement is not a single read-only SELECT
     */
    public String validate(String sql) {
        if (sql == null || sql.isBlank()) {
            throw new UnsafeSqlException("Generated SQL was empty.");
        }

        String cleaned = stripFences(sql).trim();
        // Reject stacked statements (allow a single optional trailing semicolon).
        String withoutTrailing = cleaned.endsWith(";")
                ? cleaned.substring(0, cleaned.length() - 1)
                : cleaned;
        if (withoutTrailing.contains(";")) {
            throw new UnsafeSqlException("Multiple SQL statements are not allowed.");
        }

        String upper = withoutTrailing.toUpperCase(Locale.ROOT);
        for (String word : FORBIDDEN) {
            if (upper.matches(".*\\b" + word + "\\b.*")) {
                throw new UnsafeSqlException("Statement contains a forbidden keyword: " + word);
            }
        }

        Statement parsed;
        try {
            parsed = CCJSqlParserUtil.parse(withoutTrailing);
        } catch (Exception e) {
            throw new UnsafeSqlException("Generated SQL could not be parsed.");
        }
        if (!(parsed instanceof Select)) {
            throw new UnsafeSqlException("Only read-only SELECT queries are permitted.");
        }

        return withoutTrailing;
    }

    /** Remove Markdown code fences the model sometimes wraps SQL in. */
    private String stripFences(String sql) {
        String s = sql.trim();
        if (s.startsWith("```")) {
            s = s.replaceFirst("^```[a-zA-Z]*\\n?", "");
            if (s.endsWith("```")) {
                s = s.substring(0, s.length() - 3);
            }
        }
        return s;
    }
}
