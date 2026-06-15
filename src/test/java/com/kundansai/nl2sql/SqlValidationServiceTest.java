package com.kundansai.nl2sql;

import com.kundansai.nl2sql.exception.UnsafeSqlException;
import com.kundansai.nl2sql.service.SqlValidationService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Verifies the safety guarantees of {@link SqlValidationService}: only single,
 * read-only SELECT statements survive validation.
 */
class SqlValidationServiceTest {

    private final SqlValidationService validator = new SqlValidationService();

    @Test
    void acceptsSimpleSelect() {
        String sql = "SELECT id, name FROM customers";
        assertEquals(sql, validator.validate(sql));
    }

    @Test
    void stripsTrailingSemicolonAndFences() {
        String result = validator.validate("```sql\nSELECT 1 FROM customers;\n```");
        assertEquals("SELECT 1 FROM customers", result);
    }

    @Test
    void rejectsDelete() {
        assertThrows(UnsafeSqlException.class,
                () -> validator.validate("DELETE FROM customers"));
    }

    @Test
    void rejectsDropTable() {
        assertThrows(UnsafeSqlException.class,
                () -> validator.validate("DROP TABLE customers"));
    }

    @Test
    void rejectsStackedStatements() {
        assertThrows(UnsafeSqlException.class,
                () -> validator.validate("SELECT 1 FROM customers; DROP TABLE customers"));
    }

    @Test
    void rejectsInsert() {
        assertThrows(UnsafeSqlException.class,
                () -> validator.validate("INSERT INTO customers VALUES (9, 'x', 'y', 'z')"));
    }

    @Test
    void rejectsBlank() {
        assertThrows(UnsafeSqlException.class, () -> validator.validate("   "));
    }
}
