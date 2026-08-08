package com.hireflow.scopechange;

import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import com.hireflow.config.RabbitMQConfig;
import com.hireflow.dto.ScopeChangeDTO;
import com.hireflow.entities.Milestone;
import com.hireflow.entities.Project;
import com.hireflow.entities.ScopeChangeAlert;
import com.hireflow.messaging.HireFlowEvent;
import com.hireflow.repository.MilestoneRepository;
import com.hireflow.repository.ProjectRepository;
import com.hireflow.repository.ScopeChangeAlertRepository;

@Component
public class ChatScopeChangeListener {

    private static final Logger log = LoggerFactory.getLogger(ChatScopeChangeListener.class);

    @Autowired
    private ChatScopeRuleFilter ruleFilter;

    @Autowired
    private GroqScopeClassifier groqScopeClassifier;

    @Autowired
    private ScopeChangeAlertRepository scopeChangeAlertRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private MilestoneRepository milestoneRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @RabbitListener(queues = RabbitMQConfig.SCOPE_CHANGE_QUEUE)
    public void onChatMessageSent(HireFlowEvent event) {
        try {
            Project project = projectRepository.findById(event.getProjectId()).orElse(null);
            if (project == null || project.getFreelancer() == null) {
                log.debug("Skipping scope-change detection for project {} - no freelancer assigned yet.",
                        event.getProjectId());
                return;
            }

            Map<String, Object> data = event.getData();
            String content = str(data.get("content"));
            Long chatMessageId = longVal(data.get("chatMessageId"));
            String senderName = str(data.get("senderName"));

            ChatScopeRuleFilter.RuleResult ruleResult = ruleFilter.evaluate(content);

            if (ruleResult.tier() == ScopeChangeTier.NONE) {
                log.debug("Chat message {} classified as no scope change; skipping.", chatMessageId);
                return;
            }

            String finalTier = ruleResult.tier().name();
            String finalReason = ruleResult.reason();
            String classifiedBy = "rule";

            Milestone currentMilestone = milestoneRepository.findByProjectIdOrderByCreatedAtDesc(project.getId())
                    .stream()
                    .filter(m -> !"Released".equals(m.getStatus()))
                    .findFirst()
                    .orElse(null);

            GroqScopeClassifier.ProjectContext context = new GroqScopeClassifier.ProjectContext(
                    project.getTitle(),
                    project.getDescription(),
                    currentMilestone != null ? currentMilestone.getTitle() : null,
                    currentMilestone != null ? currentMilestone.getDescription() : null
            );

            Optional<GroqScopeClassifier.GroqResult> groqResult =
                    groqScopeClassifier.classify(content, context, ruleResult.reason());

            if (groqResult.isPresent()) {
                String groqTier = groqResult.get().tier();
                if ("None".equals(groqTier)) {

                    log.debug("Groq overturned rule-based flag for chat message {} - not a real scope change.",
                            chatMessageId);
                    return;
                }
                finalTier = groqTier;
                finalReason = groqResult.get().reason();
                classifiedBy = "groq";
            }

            ScopeChangeAlert alert = new ScopeChangeAlert();
            alert.setProjectId(event.getProjectId());
            alert.setChatMessageId(chatMessageId);
            alert.setMessageSnippet(content != null && content.length() > 300 ? content.substring(0, 300) + "..." : content);
            alert.setSenderId(event.getActorUserId());
            alert.setSenderName(senderName);
            alert.setTier(finalTier);
            alert.setReason(finalReason);
            alert.setClassifiedBy(classifiedBy);

            scopeChangeAlertRepository.save(alert);
            log.info("Scope change alert saved: chatMessage={} tier={} classifiedBy={}",
                    chatMessageId, finalTier, classifiedBy);

            ScopeChangeDTO.Response dto = new ScopeChangeDTO.Response();
            dto.setId(alert.getId());
            dto.setProjectId(alert.getProjectId());
            dto.setChatMessageId(alert.getChatMessageId());
            dto.setMessageSnippet(alert.getMessageSnippet());
            dto.setSenderId(alert.getSenderId());
            dto.setSenderName(alert.getSenderName());
            dto.setTier(alert.getTier());
            dto.setReason(alert.getReason());
            dto.setClassifiedBy(alert.getClassifiedBy());
            dto.setCreatedAt(alert.getCreatedAt());

            messagingTemplate.convertAndSend("/topic/projects/" + event.getProjectId() + "/scope-alerts", dto);

        } catch (Exception e) {

            log.error("Failed to process scope-change event: {}", e.getMessage());
        }
    }

    private String str(Object o) {
        return o != null ? o.toString() : null;
    }

    private Long longVal(Object o) {
        if (o == null) return null;
        try {
            return Long.valueOf(o.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
