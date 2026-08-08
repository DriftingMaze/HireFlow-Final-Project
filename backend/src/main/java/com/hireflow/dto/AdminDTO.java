package com.hireflow.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

public class AdminDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class ResolveDisputeRequest {
        @NotBlank(message = "Resolution is required")
        private String resolution;

        @NotBlank(message = "Note is required")
        @Size(min = 10, message = "Note must be at least 10 characters")
        private String note;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class DisputeSummary {
        private Long milestoneId;
        private String milestoneTitle;
        private Long projectId;
        private String projectTitle;
        private BigDecimal amount;
        private Long clientId;
        private String clientName;
        private Long freelancerId;
        private String freelancerName;
        private String disputeReason;
        private String disputeRaisedByRole;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class DisputeEvidence {
        private MilestoneDTO.Response milestone;
        private Long projectId;
        private String projectTitle;
        private String projectDescription;
        private Long clientId;
        private String clientName;
        private Long freelancerId;
        private String freelancerName;
        private String disputeReason;
        private String disputeRaisedByRole;
        private List<MilestoneDTO.DeliverableResponse> deliverables = new ArrayList<>();
        private List<ChatDTO.Response> chatMessages = new ArrayList<>();
        private List<AuditEventDTO> timeline = new ArrayList<>();

        private List<ScopeChangeDTO.Response> scopeAlerts = new ArrayList<>();
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class AuditEventDTO {
        private String eventType;
        private String occurredAt;
        private Long actorUserId;
        private String actorName;
        private Object data;
    }
}
