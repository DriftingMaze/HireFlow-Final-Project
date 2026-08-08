package com.hireflow.scopechange;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import com.hireflow.entities.Project;
import com.hireflow.entities.ScopeChangeAlert;
import com.hireflow.entities.User;
import com.hireflow.messaging.HireFlowEvent;
import com.hireflow.repository.MilestoneRepository;
import com.hireflow.repository.ProjectRepository;
import com.hireflow.repository.ScopeChangeAlertRepository;

@ExtendWith(MockitoExtension.class)
class ChatScopeChangeListenerTest {

    @Mock
    private ChatScopeRuleFilter ruleFilter;
    @Mock
    private GroqScopeClassifier groqScopeClassifier;
    @Mock
    private ScopeChangeAlertRepository scopeChangeAlertRepository;
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private MilestoneRepository milestoneRepository;
    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Captor
    private ArgumentCaptor<ScopeChangeAlert> alertCaptor;

    @InjectMocks
    private ChatScopeChangeListener listener;

    private Project projectWithFreelancer() {
        User freelancer = new User();
        freelancer.setId(9L);

        Project project = new Project();
        project.setId(42L);
        project.setTitle("E-commerce revamp");
        project.setFreelancer(freelancer);
        return project;
    }

    private HireFlowEvent chatEvent(Long projectId, String content) {
        return new HireFlowEvent("chat.message.sent", 5L, projectId, null)
                .put("content", content)
                .put("chatMessageId", 12L)
                .put("senderName", "Jane Doe");
    }

    @BeforeEach
    void defaultStubs() {
        lenient().when(milestoneRepository.findByProjectIdOrderByCreatedAtDesc(42L)).thenReturn(List.of());
    }

    @Test
    void noFreelancerAssigned_skipsEntirelyWithoutCallingFilterOrGroq() {
        Project project = new Project();
        project.setId(42L);
        project.setFreelancer(null);

        when(projectRepository.findById(42L)).thenReturn(Optional.of(project));

        listener.onChatMessageSent(chatEvent(42L, "Can we also add a login page?"));

        verify(ruleFilter, never()).evaluate(anyString());
        verify(scopeChangeAlertRepository, never()).save(any());
    }

    @Test
    void groqUnavailable_fallsBackToRuleBasedTier() {
        when(projectRepository.findById(42L)).thenReturn(Optional.of(projectWithFreelancer()));
        when(ruleFilter.evaluate(anyString()))
                .thenReturn(new ChatScopeRuleFilter.RuleResult(ScopeChangeTier.Medium, "Message mentions \"can we also\"."));
        when(groqScopeClassifier.classify(anyString(), any(), anyString())).thenReturn(Optional.empty());
        when(scopeChangeAlertRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        listener.onChatMessageSent(chatEvent(42L, "Can we also add a login page?"));

        verify(scopeChangeAlertRepository).save(alertCaptor.capture());
        assertThat(alertCaptor.getValue().getTier()).isEqualTo("Medium");
        assertThat(alertCaptor.getValue().getClassifiedBy()).isEqualTo("rule");
    }
}
