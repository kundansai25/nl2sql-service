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
 * {@link LlmClient} backed by the Google Gemini API.
 *
 * <p>Active when {@code nl2sql.llm.provider=gemini}. Requires an API key supplied
 * via {@code nl2sql.llm.gemini.api-key} (typically sourced from an environment variable).
 * Free tier available at https://aistudio.google.com
 */
@Component
@ConditionalOnProperty(name = "nl2sql.llm.provider", havingValue = "gemini")
public class GeminiLlmClient implements LlmClient {

    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models";

    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String apiKey;
    private final String model;

    public GeminiLlmClient(org.springframework.core.env.Environment env) {
        this.apiKey = env.getProperty("nl2sql.llm.gemini.api-key", "");
        this.model  = env.getProperty("nl2sql.llm.gemini.model", "gemini-1.5-flash");
        this.restClient = RestClient.builder().baseUrl(BASE_URL).build();
    }

    @Override
    public String generateSql(String systemPrompt, String userQuestion) {
        String url = "/" + model + ":generateContent?key=" + apiKey;

        Map<String, Object> body = Map.of(
            "system_instruction", Map.of(
                "parts", List.of(Map.of("text", systemPrompt))
            ),
            "contents", List.of(
                Map.of("parts", List.of(Map.of("text", userQuestion)))
            ),
            "generationConfig", Map.of(
                "maxOutputTokens", 512,
                "temperature", 0.1      // low temperature = more deterministic SQL
            )
        );

        try {
            String raw = restClient.post()
                    .uri(url)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(raw);
            return root
                    .path("candidates").get(0)
                    .path("content")
                    .path("parts").get(0)
                    .path("text")
                    .asText("");
        } catch (Exception e) {
            throw new IllegalStateException("Gemini request failed: " + e.getMessage(), e);
        }
    }
}
