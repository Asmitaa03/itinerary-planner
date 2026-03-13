package org.vaadin.example.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.vaadin.example.model.AIPreferenceSuggestion;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Calls OpenAI Chat Completions API to suggest trip preferences from natural language.
 * Set OPENAI_API_KEY (env) or ai.openai.api-key to enable.
 */
@Service
public class AISuggestService {

    private static final String OPENAI_CHAT_URL = "https://api.openai.com/v1/chat/completions";

    @Value("${ai.openai.api-key:}")
    private String apiKey;

    @Value("${ai.openai.model:gpt-3.5-turbo}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    /**
     * Suggests trip preferences from a short user description (e.g. "beach trip 5 days under 20k").
     * Returns empty if API key is not set or the API call fails.
     */
    public Optional<AIPreferenceSuggestion> suggestPreferences(String userDescription) {
        if (!isConfigured()) {
            return Optional.empty();
        }

        String systemPrompt = """
            You are a travel assistant for trips in India. Given the user's short description of their ideal trip, \
            respond with exactly one JSON object (no markdown, no extra text) with these keys: \
            minBudget (number, INR), maxBudget (number, INR), days (number), accommodationType (string: e.g. Hotel, Hostel, Resort), \
            destination (string: one Indian city or region, e.g. Goa, Manali, Rishikesh). \
            Use realistic Indian travel budgets in INR. If the user does not specify something, use sensible defaults.
            """;

        String userMessage = "Suggest trip preferences for: " + (userDescription != null ? userDescription : "a relaxing vacation");

        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userMessage)
                ),
                "response_format", Map.of("type", "json_object"),
                "max_tokens", 256
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey.trim());

        try {
            ResponseEntity<OpenAIResponse> response = restTemplate.exchange(
                    OPENAI_CHAT_URL,
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    OpenAIResponse.class
            );

            if (response.getBody() == null || response.getBody().choices == null || response.getBody().choices.isEmpty()) {
                return Optional.empty();
            }

            String content = response.getBody().choices.get(0).message.content;
            AIPreferenceSuggestion suggestion = objectMapper.readValue(content, AIPreferenceSuggestion.class);
            return Optional.ofNullable(suggestion);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @SuppressWarnings("unused")
    private static class OpenAIResponse {
        public List<Choice> choices;

        public static class Choice {
            public Message message;
        }

        public static class Message {
            public String content;
        }
    }
}
