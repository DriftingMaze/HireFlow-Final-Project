package com.hireflow.notification.listener;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.hireflow.notification.config.RabbitMQConfig;
import com.hireflow.notification.dto.HireFlowEvent;
import com.hireflow.notification.service.EmailService;

@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    private static final String FALLBACK_PROJECT_NAME = "your project";
    private static final String FALLBACK_MILESTONE_NAME = "a milestone";

    @Autowired
    private EmailService emailService;

    @org.springframework.beans.factory.annotation.Value("${main-api.base-url:http://localhost:5000}")
    private String mainApiBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void onEvent(HireFlowEvent event) {
        try {
            Map<String, Object> project = fetchProject(event.getProjectId());
            String projectName = projectLabel(project);
            String milestoneName = milestoneLabel(project, event.getMilestoneId());

            switch (event.getEventType()) {

                case "application.submitted" -> notifyClient(project,
                        "New application on " + projectName,
                        "A freelancer has applied to " + projectName + ".");

                case "application.selected" -> notifyUser(asLong(event.getData().get("freelancerId")),
                        "You've been selected!",
                        "You were selected for " + projectName + ". Check HireFlow for details.");

                case "milestone.delivered" -> notifyClient(project,
                        "Deliverable submitted",
                        "A deliverable was submitted for " + milestoneName + " on " + projectName
                                + ". Please review it.");

                case "milestone.approved" -> notifyFreelancer(project,
                        "Milestone approved & paid",
                        milestoneName + " on " + projectName + " was approved and payment released.");

                case "milestone.disputed" -> {

                    String raisedByRole = (String) event.getData().get("raisedByRole");
                    String reason = String.valueOf(event.getData().getOrDefault("reason", ""));
                    String subject = "A dispute was raised on " + milestoneName;
                    String body = "A dispute was raised on " + milestoneName + " (" + projectName
                            + "). Reason: " + reason + ". An admin will review it shortly.";

                    if ("Client".equals(raisedByRole)) {
                        notifyFreelancer(project, subject, body);
                    } else {
                        notifyClient(project, subject, body);
                    }
                }

                case "milestone.revision_requested" -> notifyFreelancer(project,
                        "Revision requested",
                        "The client requested changes on " + milestoneName + " (" + projectName
                                + "). Please review the note and resubmit.");

                case "payment.completed" -> notifyFreelancer(project,
                        "Milestone funded",
                        milestoneName + " on " + projectName + " has been funded and is ready to work on.");

                case "dispute.resolved" -> notifyClient(project,
                        "Dispute resolved",
                        "The dispute on " + milestoneName + " (" + projectName + ") has been resolved: "
                                + event.getData().getOrDefault("resolution", ""));

                case "rating.submitted" -> notifyUser(asLong(event.getData().get("rateeId")),
                        "You received a new rating",
                        "You received a new rating on " + projectName + ".");

                default -> log.debug("No notification rule for event type '{}'; ignoring.", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Failed to process notification for event '{}': {}", event.getEventType(), e.getMessage());
        }
    }

    private void notifyUser(Long userId, String subject, String body) {
        if (userId == null) return;
        String email = fetchUserEmail(userId);
        emailService.send(email, subject, body);
    }

    private void notifyClient(Map<String, Object> project, String subject, String body) {
        notifyUser(project != null ? asLong(project.get("clientId")) : null, subject, body);
    }

    private void notifyFreelancer(Map<String, Object> project, String subject, String body) {
        notifyUser(project != null ? asLong(project.get("freelancerId")) : null, subject, body);
    }

    private String projectLabel(Map<String, Object> project) {
        if (project == null) return FALLBACK_PROJECT_NAME;
        Object title = project.get("title");
        return title != null && !title.toString().isBlank() ? "your project '" + title + "'" : FALLBACK_PROJECT_NAME;
    }

    @SuppressWarnings("unchecked")
    private String milestoneLabel(Map<String, Object> project, Long milestoneId) {
        if (project == null || milestoneId == null) return FALLBACK_MILESTONE_NAME;
        Object milestonesObj = project.get("milestones");
        if (!(milestonesObj instanceof List<?> milestones)) return FALLBACK_MILESTONE_NAME;

        for (Object m : milestones) {
            if (!(m instanceof Map)) continue;
            Map<String, Object> milestone = (Map<String, Object>) m;
            if (milestoneId.equals(asLong(milestone.get("id")))) {
                Object title = milestone.get("title");
                return title != null && !title.toString().isBlank() ? "milestone '" + title + "'" : FALLBACK_MILESTONE_NAME;
            }
        }
        return FALLBACK_MILESTONE_NAME;
    }

    private Long asLong(Object value) {
        if (value == null) return null;
        if (value instanceof Number number) return number.longValue();
        try {
            return Long.valueOf(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private String fetchUserEmail(Long userId) {
        try {
            Map<String, Object> user = restTemplate.getForObject(
                    mainApiBaseUrl + "/api/users/" + userId, Map.class);
            return user != null ? (String) user.get("email") : null;
        } catch (RestClientException e) {
            log.warn("Could not resolve email for user {}: {}", userId, e.getMessage());
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchProject(Long projectId) {
        if (projectId == null) return null;
        try {
            return restTemplate.getForObject(mainApiBaseUrl + "/api/projects/" + projectId, Map.class);
        } catch (RestClientException e) {
            log.warn("Could not resolve project {}: {}", projectId, e.getMessage());
            return null;
        }
    }
}
