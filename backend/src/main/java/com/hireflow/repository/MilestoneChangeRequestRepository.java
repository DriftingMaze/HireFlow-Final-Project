package com.hireflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hireflow.entities.MilestoneChangeRequest;

public interface MilestoneChangeRequestRepository extends JpaRepository<MilestoneChangeRequest, Long> {

    List<MilestoneChangeRequest> findByProjectIdOrderByCreatedAtDesc(Long projectId);

    boolean existsByTargetMilestoneIdAndStatus(Long milestoneId, String status);
}
