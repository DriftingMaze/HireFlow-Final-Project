package com.hireflow.notification.dto;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class HireFlowEvent {

    private String eventType;
    private LocalDateTime occurredAt;
    private Long actorUserId;
    private Long projectId;
    private Long milestoneId;
    private Map<String, Object> data = new HashMap<>();

    public HireFlowEvent() {
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }

    public Long getActorUserId() {
        return actorUserId;
    }

    public void setActorUserId(Long actorUserId) {
        this.actorUserId = actorUserId;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getMilestoneId() {
        return milestoneId;
    }

    public void setMilestoneId(Long milestoneId) {
        this.milestoneId = milestoneId;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "HireFlowEvent{" +
                "eventType='" + eventType + '\'' +
                ", occurredAt=" + occurredAt +
                ", actorUserId=" + actorUserId +
                ", projectId=" + projectId +
                ", milestoneId=" + milestoneId +
                ", data=" + data +
                '}';
    }
}
