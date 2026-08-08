package com.hireflow.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

public class AuthDTO {

    private static final String PASSWORD_PATTERN = "^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).+$";
    private static final String PASSWORD_MESSAGE = "Password must contain at least one uppercase letter, one number, and one special character.";
    private static final String PHONE_PATTERN = "^\\d{10}$";
    private static final String PHONE_MESSAGE = "Phone number must be exactly 10 digits.";

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class RegisterRequest {
        @NotBlank(message = "Full name is required")
        @Size(min = 3, message = "Full name must be at least 3 characters")
        private String fullName;

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        @Pattern(regexp = PASSWORD_PATTERN, message = PASSWORD_MESSAGE)
        private String password;

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = PHONE_PATTERN, message = PHONE_MESSAGE)
        private String phone;

        @NotBlank(message = "Role is required")
        private String role = "Freelancer";
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class LoginRequest {
        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        private String email;

        @NotBlank(message = "Password is required")
        private String password;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class ForgotPasswordRequest {
        @NotBlank(message = "Registered email is required")
        @Email(message = "Enter a valid email address")
        private String registeredEmail;

        @NotBlank(message = "Delivery email is required")
        @Email(message = "Enter a valid email address")
        private String deliveryEmail;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class ResetPasswordRequest {
        @NotBlank(message = "Token is required")
        private String token;

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        private String email;

        @NotBlank(message = "New password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        @Pattern(regexp = PASSWORD_PATTERN, message = PASSWORD_MESSAGE)
        private String newPassword;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class AuthResponse {
        private String token;
        private String refreshToken;
        private UserDTO.Response user;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class RefreshRequest {
        @NotBlank(message = "Refresh token is required")
        private String refreshToken;
    }
}
