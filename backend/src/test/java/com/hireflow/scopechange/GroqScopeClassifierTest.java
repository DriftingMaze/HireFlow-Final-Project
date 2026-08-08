package com.hireflow.scopechange;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class GroqScopeClassifierTest {

    @Mock
    private RestTemplate restTemplate;

    private GroqScopeClassifier classifier;

    private final GroqScopeClassifier.ProjectContext context = new GroqScopeClassifier.ProjectContext(
            "E-commerce revamp",
            "Rebuild the storefront with a new checkout flow.",
            "Checkout flow",
            "Build the new checkout flow.");

    @BeforeEach
    void setUp() {
        classifier = new GroqScopeClassifier();
        ReflectionTestUtils.setField(classifier, "restTemplate", restTemplate);
        ReflectionTestUtils.setField(classifier, "enabled", true);
        ReflectionTestUtils.setField(classifier, "apiKey", "test-api-key");
        ReflectionTestUtils.setField(classifier, "model", "llama-3.3-70b-versatile");
        ReflectionTestUtils.setField(classifier, "apiBaseUrl", "https://api.groq.com/openai/v1/chat/completions");
    }

    private Map<String, Object> groqResponse(String content) {
        return Map.of("choices", List.of(Map.of("message", Map.of("content", content))));
    }

    @Test
    void disabled_neverCallsApi() {
        ReflectionTestUtils.setField(classifier, "enabled", false);

        Optional<GroqScopeClassifier.GroqResult> result =
                classifier.classify("Can we also add a login page?", context, "rule reason");

        assertThat(result).isEmpty();
        verify(restTemplate, never()).postForObject(anyString(), any(), eq(Map.class));
    }

    @Test
    void parsesTierAndReason_fromWellFormedResponse() {
        when(restTemplate.postForObject(anyString(), any(), eq(Map.class)))
                .thenReturn(groqResponse("TIER: Major\nREASON: This is a full replatform, not a tweak."));

        Optional<GroqScopeClassifier.GroqResult> result =
                classifier.classify("Can we rebuild this in a different framework?", context, "rule reason");

        assertThat(result).isPresent();
        assertThat(result.get().tier()).isEqualTo("Major");
    }
}
