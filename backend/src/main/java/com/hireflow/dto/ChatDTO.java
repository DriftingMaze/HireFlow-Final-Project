package com.hireflow.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

public class ChatDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class SendRequest {
        @NotBlank(message = "Message cannot be empty")
        @Size(max = 5000, message = "Message is too long")
        private String content;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class Response {
        private Long id;
        private String content;
        private LocalDateTime sentAt;
        private Long projectId;
        private Long senderId;
        private String senderName;
    }
}
