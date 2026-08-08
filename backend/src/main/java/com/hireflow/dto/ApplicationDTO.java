package com.hireflow.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

public class ApplicationDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class ApplyRequest {
        @NotBlank(message = "Proposal is required")
        @Size(min = 50, max = 2000, message = "Proposal must be between 50 and 2000 characters")
        private String proposal;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class Response {
        private Long id;
        private String proposal;
        private String status;
        private LocalDateTime appliedAt;
        private Long projectId;
        private String projectTitle;
        private Long freelancerId;
        private String freelancerName;
        private Long clientId;
        private String clientName;
    }
}
