package com.hireflow.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "scope_change_alerts")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class ScopeChangeAlert extends BaseEntity {

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "chat_message_id", nullable = false)
    private Long chatMessageId;

    @Column(name = "message_snippet", length = 500)
    private String messageSnippet;

    @Column(name = "sender_id")
    private Long senderId;

    private String senderName;

    @Column(nullable = false, length = 10)
    private String tier;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String reason;

    @Column(name = "classified_by", nullable = false, length = 10)
    private String classifiedBy;

    @Column(name = "dismissed", nullable = false)
    private boolean dismissed = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
