package com.hireflow.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

public class ProjectDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class CreateRequest {
        @NotBlank(message = "Title is required")
        @Size(min = 5, message = "Title must be at least 5 characters")
        private String title;

        @NotBlank(message = "Description is required")
        @Size(min = 30, max = 5000, message = "Description must be between 30 and 5000 characters")
        private String description;

        @DecimalMin(value = "1", message = "Budget must be at least 1")
        private BigDecimal budget;

        private List<MilestoneDTO.CreateRequest> milestones = new ArrayList<>();
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class UpdateRequest {
        @Size(min = 5, message = "Title must be at least 5 characters")
        private String title;

        @Size(max = 5000, message = "Description must be at most 5000 characters")
        private String description;

        @DecimalMin(value = "1", message = "Budget must be at least 1")
        private BigDecimal budget;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class Response {
        private Long id;
        private String title;
        private String description;
        private BigDecimal budget;
        private String status;
        private LocalDateTime createdAt;
        private Long clientId;
        private String clientName;
        private Long freelancerId;
        private String freelancerName;
        private List<MilestoneDTO.Response> milestones = new ArrayList<>();
    }
}
