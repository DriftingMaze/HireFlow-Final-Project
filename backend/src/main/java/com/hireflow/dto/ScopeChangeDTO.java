package com.hireflow.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

public class ScopeChangeDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class Response {
        private Long id;
        private Long projectId;
        private Long chatMessageId;
        private String messageSnippet;
        private Long senderId;
        private String senderName;
        private String tier;
        private String reason;
        private String classifiedBy;
        private boolean dismissed;
        private LocalDateTime createdAt;
    }
}
