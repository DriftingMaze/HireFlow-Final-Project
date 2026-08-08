package com.hireflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.hireflow.entities.Project;

public interface ProjectRepository extends JpaRepository<Project, Long>, JpaSpecificationExecutor<Project> {

    List<Project> findByStatusOrderByCreatedAtDesc(String status);

    List<Project> findAllByOrderByCreatedAtDesc();

    List<Project> findByClientIdOrderByCreatedAtDesc(Long clientId);

    List<Project> findByFreelancerIdOrderByCreatedAtDesc(Long freelancerId);
}
