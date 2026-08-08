package com.hireflow.scopechange;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Component;

@Component
public class ChatScopeRuleFilter {

    private static final List<String> MAJOR_SIGNALS = List.of(
            "scrap this", "start over", "completely different", "entirely different",
            "throw away", "redo everything", "change the whole", "different direction entirely"
    );

    private static final List<String> MEDIUM_SIGNALS = List.of(
            "can we also", "can you also", "instead of", "what about adding",
            "in addition to", "on top of that", "change the scope", "extra feature",
            "additional page", "additional feature", "new requirement", "also need",
            "also want", "actually can you", "one more thing we need"
    );

    private static final List<String> MINOR_SIGNALS = List.of(
            "one more thing", "small addition", "quick add", "small change",
            "slightly different", "small tweak", "minor addition"
    );

    public RuleResult evaluate(String messageContent) {
        if (messageContent == null || messageContent.isBlank()) {
            return new RuleResult(ScopeChangeTier.NONE, "Empty message.");
        }

        String text = messageContent.toLowerCase(Locale.ROOT);

        for (String signal : MAJOR_SIGNALS) {
            if (text.contains(signal)) {
                return new RuleResult(ScopeChangeTier.Major,
                        "Message language suggests a substantial change of direction (\"" + signal + "\").");
            }
        }
        for (String signal : MEDIUM_SIGNALS) {
            if (text.contains(signal)) {
                return new RuleResult(ScopeChangeTier.Medium,
                        "Message language suggests additional work being requested (\"" + signal + "\").");
            }
        }
        for (String signal : MINOR_SIGNALS) {
            if (text.contains(signal)) {
                return new RuleResult(ScopeChangeTier.Minor,
                        "Message language suggests a small addition (\"" + signal + "\").");
            }
        }

        return new RuleResult(ScopeChangeTier.NONE, "No scope-change language detected.");
    }

    public record RuleResult(ScopeChangeTier tier, String reason) {
    }
}
