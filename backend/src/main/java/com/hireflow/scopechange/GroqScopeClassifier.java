package com.hireflow.scopechange;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class GroqScopeClassifier {

    private static final Logger log = LoggerFactory.getLogger(GroqScopeClassifier.class);

    @Value("${groq.enabled:false}")
    private boolean enabled;

    @Value("${groq.api-key:}")
    private String apiKey;

    @Value("${groq.model:llama-3.3-70b-versatile}")
    private String model;

    @Value("${groq.api-base-url:https://api.groq.com/openai/v1/chat/completions}")
    private String apiBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public Optional<GroqResult> classify(String messageContent, ProjectContext context, String ruleReason) {
        if (!enabled || apiKey.isBlank()) {
            return Optional.empty();
        }

        StringBuilder agreedScope = new StringBuilder();
        agreedScope.append("Project: \"").append(context.projectTitle()).append("\"\n");
        agreedScope.append("Project description (the originally agreed scope): ")
                .append(blankToNone(context.projectDescription())).append("\n");
        if (context.milestoneTitle() != null) {
            agreedScope.append("Current milestone in progress: \"").append(context.milestoneTitle()).append("\"\n");
            agreedScope.append("Milestone description: ").append(blankToNone(context.milestoneDescription())).append("\n");
        } else {
            agreedScope.append("There is no active (non-completed) milestone right now.\n");
        }

        String prompt = "You are monitoring the chat between a client and a freelancer on a freelance "
                + "marketplace. Here is what was actually agreed upon for this project:\n\n"
                + agreedScope
                + "\nThe client or freelancer just sent this message:\n\n\"" + messageContent + "\"\n\n"
                + "A quick keyword scan flagged it as possibly requesting a scope change, for this reason: "
                + ruleReason + "\n\n"
                + "Compare the message against the project description and current milestone above, and decide "
                + "if it's genuinely asking for work beyond what was agreed (a scope change). If so, classify it "
                + "as Minor, Medium, or Major:\n"
                + "- Minor: small clarification or tiny addition, doesn't meaningfully change effort.\n"
                + "- Medium: noticeable new work or a real change to what's being delivered, beyond the "
                + "description/milestone above.\n"
                + "- Major: fundamentally different or significantly larger scope than what was agreed.\n"
                + "If the message is actually covered by the project description or milestone already (not new "
                + "work), or it's just a question, status update, or casual conversation that happened to match "
                + "a keyword, respond with tier NONE.\n\n"
                + "Respond with exactly two lines:\nTIER: <NONE|Minor|Medium|Major>\nREASON: <one plain sentence>";

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> body = Map.of(
                    "model", model,
                    "messages", List.of(Map.of("role", "user", "content", prompt)),
                    "temperature", 0.1,
                    "max_tokens", 100
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            Map response = restTemplate.postForObject(apiBaseUrl, entity, Map.class);

            String text = extractText(response);
            return parseResponse(text);
        } catch (RestClientException e) {
            log.warn("Groq scope classification call failed, falling back to rule-based tier only: {}", e.getMessage());
            return Optional.empty();
        } catch (Exception e) {
            log.warn("Groq scope classification response could not be parsed, falling back to rule-based tier: {}", e.getMessage());
            return Optional.empty();
        }
    }

    @SuppressWarnings("unchecked")
    private String extractText(Map response) {
        if (response == null) return "";
        Object choices = response.get("choices");
        if (choices instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof Map<?, ?> first) {
            Object message = first.get("message");
            if (message instanceof Map<?, ?> messageMap) {
                Object content = messageMap.get("content");
                return content != null ? content.toString() : "";
            }
        }
        return "";
    }

    private Optional<GroqResult> parseResponse(String text) {
        if (text == null || text.isBlank()) return Optional.empty();

        String tier = null;
        String reason = null;
        for (String line : text.split("\n")) {
            String trimmed = line.trim();
            if (trimmed.toUpperCase().startsWith("TIER:")) {
                String value = trimmed.substring(5).trim();
                if (value.equalsIgnoreCase("NONE") || value.equalsIgnoreCase("Minor")
                        || value.equalsIgnoreCase("Medium") || value.equalsIgnoreCase("Major")) {
                    tier = value.substring(0, 1).toUpperCase() + value.substring(1).toLowerCase();
                }
            } else if (trimmed.toUpperCase().startsWith("REASON:")) {
                reason = trimmed.substring(7).trim();
            }
        }

        if (tier == null) return Optional.empty();
        return Optional.of(new GroqResult(tier, reason != null ? reason : "Groq classified this as a " + tier + " scope change."));
    }

    private String blankToNone(String s) {
        return (s == null || s.isBlank()) ? "(none provided)" : s;
    }

    public record GroqResult(String tier, String reason) {
    }

    public record ProjectContext(
            String projectTitle,
            String projectDescription,
            String milestoneTitle,
            String milestoneDescription
    ) {
    }
}
