package com.hireflow.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

public class UserDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class Response {
        private Long id;
        private String fullName;
        private String email;
        private String phone;
        private String role;
        private String bio;
        private String skills;

        @JsonProperty("isBlocked")
        private boolean blocked;

        private LocalDateTime createdAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class UpdateProfileRequest {
        @Size(min = 3, message = "Full name must be at least 3 characters")
        private String fullName;

        @Pattern(regexp = "^\\d{10}$", message = "Phone number must be exactly 10 digits.")
        private String phone;

        @Size(max = 500, message = "Bio must be at most 500 characters")
        private String bio;

        private String skills;
    }
}
