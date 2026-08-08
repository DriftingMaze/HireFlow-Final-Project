package com.hireflow.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hireflow.config.UserPrincipal;
import com.hireflow.dto.PaymentDTO;
import com.hireflow.service.PaymentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payments")
public class PaymentsController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create-order/{milestoneId}")
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<PaymentDTO.OrderResponse> createOrder(@AuthenticationPrincipal UserPrincipal principal,
                                                                  @PathVariable Long milestoneId) {
        return ResponseEntity.ok(paymentService.createOrder(principal.getId(), milestoneId));
    }

    @PostMapping("/verify")
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<Map<String, String>> verifyPayment(@AuthenticationPrincipal UserPrincipal principal,
                                                               @Valid @RequestBody PaymentDTO.VerifyRequest dto) {
        return ResponseEntity.ok(ResponseUtil.message(paymentService.verifyPayment(principal.getId(), dto)));
    }
}
