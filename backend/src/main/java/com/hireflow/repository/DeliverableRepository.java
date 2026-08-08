package com.hireflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hireflow.entities.Deliverable;

public interface DeliverableRepository extends JpaRepository<Deliverable, Long> {

    List<Deliverable> findByMilestoneIdOrderByUploadedAtDesc(Long milestoneId);
}
