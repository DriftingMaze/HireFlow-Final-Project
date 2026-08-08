package com.hireflow.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

public class ContactDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class Request {
        @NotBlank(message = "Full name is required")
        @Size(min = 3, message = "Full name must be at least 3 characters")
        private String fullName;

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        private String email;

        @NotBlank(message = "Subject is required")
        @Size(min = 5, message = "Subject must be at least 5 characters")
        private String subject;

        @NotBlank(message = "Message is required")
        @Size(min = 20, message = "Message must be at least 20 characters")
        private String message;
    }
}
