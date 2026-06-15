package com.kundansai.nl2sql.llm;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Deterministic, offline {@link LlmClient} used for local development, demos, and tests.
 *
 * <p>Active by default (or when {@code nl2sql.llm.provider=stub}). It maps a handful of
 * common phrasings against the sample e-commerce schema to fixed SQL so the full request
 * pipeline — generation, validation, execution, caching — can be exercised without an
 * API key or network access.
 */
@Component
@ConditionalOnProperty(name = "nl2sql.llm.provider", havingValue = "stub", matchIfMissing = true)
public class StubLlmClient implements LlmClient {

    @Override
    public String generateSql(String systemPrompt, String userQuestion) {
        String q = userQuestion.toLowerCase(Locale.ROOT);

        if (q.contains("how many") && q.contains("customer")) {
            return "SELECT COUNT(*) AS customer_count FROM customers;";
        }
        if (q.contains("top") && q.contains("product")) {
            return """
                   SELECT p.name, SUM(oi.quantity) AS units_sold
                   FROM order_items oi
                   JOIN products p ON p.id = oi.product_id
                   GROUP BY p.name
                   ORDER BY units_sold DESC
                   LIMIT 5;""";
        }
        if (q.contains("revenue") || q.contains("total sales")) {
            return """
                   SELECT SUM(oi.quantity * oi.unit_price) AS total_revenue
                   FROM order_items oi;""";
        }
        if (q.contains("recent") && q.contains("order")) {
            return """
                   SELECT o.id, c.name AS customer, o.status, o.created_at
                   FROM orders o
                   JOIN customers c ON c.id = o.customer_id
                   ORDER BY o.created_at DESC
                   LIMIT 10;""";
        }
        // Safe default: list customers
        return "SELECT id, name, email, country FROM customers ORDER BY id LIMIT 20;";
    }
}
