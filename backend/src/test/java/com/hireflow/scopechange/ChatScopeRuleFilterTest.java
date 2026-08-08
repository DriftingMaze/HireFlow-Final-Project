package com.hireflow.scopechange;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ChatScopeRuleFilterTest {

    private final ChatScopeRuleFilter filter = new ChatScopeRuleFilter();

    @Test
    void ordinaryChat_isTierNone() {
        ChatScopeRuleFilter.RuleResult result = filter.evaluate("Sounds good, thanks!");

        assertThat(result.tier()).isEqualTo(ScopeChangeTier.NONE);
    }

    @Test
    void mediumSignal_isTierMedium() {
        ChatScopeRuleFilter.RuleResult result = filter.evaluate("Can we also add a newsletter signup form?");

        assertThat(result.tier()).isEqualTo(ScopeChangeTier.Medium);
    }

    @Test
    void majorSignal_isTierMajor() {
        ChatScopeRuleFilter.RuleResult result = filter.evaluate("Let's scrap this and start over with a new design.");

        assertThat(result.tier()).isEqualTo(ScopeChangeTier.Major);
    }
}
