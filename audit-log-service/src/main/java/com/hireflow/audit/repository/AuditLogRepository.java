package com.hireflow.audit.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.hireflow.audit.document.AuditLogEntry;

public interface AuditLogRepository extends MongoRepository<AuditLogEntry, String> {

    List<AuditLogEntry> findByProjectIdOrderByOccurredAtAsc(Long projectId);

    List<AuditLogEntry> findByMilestoneIdOrderByOccurredAtAsc(Long milestoneId);
}
