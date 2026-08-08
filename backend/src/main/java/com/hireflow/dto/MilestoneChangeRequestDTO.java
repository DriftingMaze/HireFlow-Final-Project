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

public class MilestoneChangeRequestDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class ProposeRequest {
        @NotBlank(message = "Title is required")
        private String title;

        @Size(max = 3000, message = "Description must be at most 3000 characters")
        private String description;

        @DecimalMin(value = "1", message = "Amount must be at least 1")
        private BigDecimal amount;

        private LocalDate dueDate;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class RespondRequest {
        private String note;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class Response {
        private Long id;
        private String type;
        private String status;
        private String proposedTitle;
        private String proposedDescription;
        private BigDecimal proposedAmount;
        private LocalDate proposedDueDate;
        private Long projectId;
        private String projectTitle;
        private Long targetMilestoneId;
        private String targetMilestoneTitle;
        private String targetMilestoneStatus;

        private boolean refundRequired;
        private Long requestedById;
        private String requestedByName;
        private String responseNote;
        private LocalDateTime createdAt;
        private LocalDateTime respondedAt;
    }
}
