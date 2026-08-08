package com.hireflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hireflow.entities.Milestone;

public interface MilestoneRepository extends JpaRepository<Milestone, Long> {

    List<Milestone> findByStatusOrderByCreatedAtDesc(String status);

    List<Milestone> findByProjectIdOrderByCreatedAtDesc(Long projectId);
}
