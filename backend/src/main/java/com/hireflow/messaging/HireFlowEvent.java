package com.hireflow.messaging;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class HireFlowEvent {

    private String eventType;
    private LocalDateTime occurredAt = LocalDateTime.now();
    private Long actorUserId;
    private Long projectId;
    private Long milestoneId;
    private Map<String, Object> data = new HashMap<>();

    public HireFlowEvent(String eventType, Long actorUserId, Long projectId, Long milestoneId) {
        this.eventType = eventType;
        this.actorUserId = actorUserId;
        this.projectId = projectId;
        this.milestoneId = milestoneId;
        this.occurredAt = LocalDateTime.now();
    }

    public HireFlowEvent put(String key, Object value) {
        this.data.put(key, value);
        return this;
    }
}
