package com.hireflow.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

public class RatingDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class CreateRequest {
        @NotNull(message = "Score is required")
        @Min(value = 1, message = "Score must be between 1 and 5")
        @Max(value = 5, message = "Score must be between 1 and 5")
        private Integer score;

        @Size(max = 1000, message = "Comment must be under 1000 characters")
        private String comment;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class Response {
        private Long id;
        private int score;
        private String comment;
        private LocalDateTime createdAt;
        private Long projectId;
        private String projectTitle;
        private Long raterId;
        private String raterName;
        private Long rateeId;
        private String rateeName;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class UserRatingSummary {
        private Long userId;
        private Double averageScore;
        private long totalRatings;
    }
}
