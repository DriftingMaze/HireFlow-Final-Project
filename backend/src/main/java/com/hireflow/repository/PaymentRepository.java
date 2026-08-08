package com.hireflow.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hireflow.entities.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByMilestoneIdAndRazorpayOrderId(Long milestoneId, String razorpayOrderId);

    Optional<Payment> findTopByMilestoneIdAndStatusOrderByCreatedAtDesc(Long milestoneId, String status);
}
