package com.kundansai.nl2sql;

import com.kundansai.nl2sql.dto.QueryResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end test of the request pipeline using the default offline stub LLM and the
 * in-memory H2 sample database. Exercises generation, validation, and execution.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QueryControllerIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void countCustomersReturnsRows() {
        ResponseEntity<QueryResponse> response = rest.postForEntity(
                "/api/query",
                Map.of("question", "How many customers are there?"),
                QueryResponse.class);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().generatedSql().toUpperCase()).contains("SELECT");
        assertThat(response.getBody().rows()).isNotEmpty();
    }

    @Test
    void topProductsReturnsRankedRows() {
        ResponseEntity<QueryResponse> response = rest.postForEntity(
                "/api/query",
                Map.of("question", "What are the top products by units sold?"),
                QueryResponse.class);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody().rowCount()).isGreaterThan(0);
    }
}
