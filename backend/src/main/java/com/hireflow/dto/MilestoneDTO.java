package com.hireflow.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

public class MilestoneDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class CreateRequest {
        @NotBlank(message = "Title is required")
        private String title;

        @Size(max = 3000, message = "Description must be at most 3000 characters")
        private String description;

        @DecimalMin(value = "1", message = "Amount must be at least 1")
        private BigDecimal amount;

        private LocalDate dueDate;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class UpdateRequest {
        private String title;

        @Size(max = 3000, message = "Description must be at most 3000 characters")
        private String description;

        private BigDecimal amount;
        private LocalDate dueDate;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class DisputeRequest {
        @jakarta.validation.constraints.NotBlank(message = "Please explain why you're raising this dispute")
        @jakarta.validation.constraints.Size(min = 10, message = "Reason must be at least 10 characters")
        private String reason;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class RevisionRequest {
        @jakarta.validation.constraints.NotBlank(message = "Please explain what needs to change")
        @jakarta.validation.constraints.Size(min = 10, message = "Note must be at least 10 characters")
        private String note;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class Response {
        private Long id;
        private String title;
        private String description;
        private BigDecimal amount;
        private LocalDate dueDate;
        private String status;
        private String disputeNote;
        private String disputeReason;
        private String disputeRaisedByRole;
        private String revisionNote;
        private Long projectId;
        private LocalDateTime createdAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class DeliverableResponse {
        private Long id;
        private String fileName;
        private String fileUrl;
        private long fileSize;
        private LocalDateTime uploadedAt;
        private Long milestoneId;
    }
}
