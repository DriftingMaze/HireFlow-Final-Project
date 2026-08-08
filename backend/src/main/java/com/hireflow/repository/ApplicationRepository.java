package com.hireflow.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hireflow.entities.Application;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByProjectIdAndFreelancerId(Long projectId, Long freelancerId);

    List<Application> findByProjectIdOrderByAppliedAtDesc(Long projectId);

    List<Application> findByFreelancerIdOrderByAppliedAtDesc(Long freelancerId);

    Optional<Application> findByProjectIdAndFreelancerId(Long projectId, Long freelancerId);
}
