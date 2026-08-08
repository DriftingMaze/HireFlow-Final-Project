package com.hireflow.client;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.hireflow.dto.AdminDTO;

@Component
public class AuditClient {

    private static final Logger log = LoggerFactory.getLogger(AuditClient.class);

    @Value("${audit-service.base-url:http://localhost:5002}")
    private String auditServiceBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public List<AdminDTO.AuditEventDTO> getMilestoneTimeline(Long milestoneId) {
        try {
            AdminDTO.AuditEventDTO[] events = restTemplate.getForObject(
                    auditServiceBaseUrl + "/api/audit/milestone/" + milestoneId,
                    AdminDTO.AuditEventDTO[].class);
            return events != null ? Arrays.asList(events) : List.of();
        } catch (RestClientException e) {
            log.warn("Audit Log service unreachable while fetching timeline for milestone {}: {}",
                    milestoneId, e.getMessage());
            return List.of();
        }
    }

    public List<AdminDTO.AuditEventDTO> getProjectTimeline(Long projectId) {
        try {
            AdminDTO.AuditEventDTO[] events = restTemplate.getForObject(
                    auditServiceBaseUrl + "/api/audit/project/" + projectId,
                    AdminDTO.AuditEventDTO[].class);
            return events != null ? Arrays.asList(events) : List.of();
        } catch (RestClientException e) {
            log.warn("Audit Log service unreachable while fetching timeline for project {}: {}",
                    projectId, e.getMessage());
            return List.of();
        }
    }
}
