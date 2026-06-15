package com.kundansai.nl2sql.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * {@link LlmClient} backed by the Anthropic Messages API.
 *
 * <p>Active when {@code nl2sql.llm.provider=anthropic}. Requires an API key supplied
 * via {@code nl2sql.llm.anthropic.api-key} (typically sourced from an environment
 * variable). The key is never logged.
 */
@Component
@ConditionalOnProperty(name = "nl2sql.llm.provider", havingValue = "anthropic")
public class AnthropicLlmClient implements LlmClient {

    private static final String ENDPOINT = "https://api.anthropic.com/v1/messages";
    private static final String ANTHROPIC_VERSION = "2023-06-01";

    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String apiKey;
    private final String model;

    public AnthropicLlmClient(
            org.springframework.core.env.Environment env) {
        this.apiKey = env.getProperty("nl2sql.llm.anthropic.api-key", "");
        this.model = env.getProperty("nl2sql.llm.anthropic.model", "claude-sonnet-4-6");
        this.restClient = RestClient.builder().baseUrl(ENDPOINT).build();
    }

    @Override
    public String generateSql(String systemPrompt, String userQuestion) {
        Map<String, Object> body = Map.of(
                "model", model,
                "max_tokens", 512,
                "system", systemPrompt,
                "messages", List.of(Map.of("role", "user", "content", userQuestion))
        );

        try {
            String raw = restClient.post()
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", ANTHROPIC_VERSION)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(raw);
            JsonNode content = root.path("content");
            if (content.isArray() && content.size() > 0) {
                return content.get(0).path("text").asText("");
            }
            return "";
        } catch (Exception e) {
            throw new IllegalStateException("LLM request failed: " + e.getMessage(), e);
        }
    }
}
