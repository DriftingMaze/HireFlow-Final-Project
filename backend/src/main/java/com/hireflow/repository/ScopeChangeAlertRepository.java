package com.hireflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hireflow.entities.ScopeChangeAlert;

public interface ScopeChangeAlertRepository extends JpaRepository<ScopeChangeAlert, Long> {

    List<ScopeChangeAlert> findByProjectIdOrderByCreatedAtDesc(Long projectId);

    List<ScopeChangeAlert> findByProjectIdAndDismissedFalseOrderByCreatedAtDesc(Long projectId);
}
