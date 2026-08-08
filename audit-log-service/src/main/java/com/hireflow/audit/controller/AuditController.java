package com.hireflow.audit.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hireflow.audit.document.AuditLogEntry;
import com.hireflow.audit.dto.AuditEventResponse;
import com.hireflow.audit.repository.AuditLogRepository;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<AuditEventResponse>> getProjectTimeline(@PathVariable Long projectId) {
        List<AuditEventResponse> timeline = auditLogRepository.findByProjectIdOrderByOccurredAtAsc(projectId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
        return ResponseEntity.ok(timeline);
    }

    @GetMapping("/milestone/{milestoneId}")
    public ResponseEntity<List<AuditEventResponse>> getMilestoneTimeline(@PathVariable Long milestoneId) {
        List<AuditEventResponse> timeline = auditLogRepository.findByMilestoneIdOrderByOccurredAtAsc(milestoneId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
        return ResponseEntity.ok(timeline);
    }

    private AuditEventResponse mapToDto(AuditLogEntry entry) {
        AuditEventResponse dto = new AuditEventResponse();
        dto.setEventType(entry.getEventType());
        dto.setOccurredAt(entry.getOccurredAt() != null ? entry.getOccurredAt().toString() : null);
        dto.setActorUserId(entry.getActorUserId());
        dto.setData(entry.getData());
        return dto;
    }
}
