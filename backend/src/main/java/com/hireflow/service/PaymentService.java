package com.hireflow.service;

import java.math.BigDecimal;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.hireflow.dto.PaymentDTO;
import com.hireflow.entities.Milestone;
import com.hireflow.entities.Payment;
import com.hireflow.exceptions.ApiException;
import com.hireflow.exceptions.ResourceNotFoundException;
import com.hireflow.repository.MilestoneRepository;
import com.hireflow.repository.PaymentRepository;
import com.hireflow.messaging.EventPublisher;
import com.hireflow.messaging.HireFlowEvent;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PaymentService {

    private static final String RAZORPAY_ORDERS_URL = "https://api.razorpay.com/v1/orders";

    @Autowired
    private MilestoneRepository milestoneRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private EventPublisher eventPublisher;

    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret}")
    private String keySecret;

    private final RestTemplate restTemplate = new RestTemplate();

    @Transactional
    public PaymentDTO.OrderResponse createOrder(Long currentUserId, Long milestoneId) {
        Milestone milestone = milestoneRepository.findById(milestoneId)
                .filter(m -> m.getProject().getClient().getId().equals(currentUserId))
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found."));

        if (!"Created".equals(milestone.getStatus())) {
            throw new ApiException("Milestone already funded.");
        }
        if (!"Assigned".equals(milestone.getProject().getStatus())) {
            throw new ApiException("Project must be assigned to a freelancer first.");
        }

        boolean earlierUnreleased = milestone.getProject().getMilestones().stream()
                .filter(m -> !m.getId().equals(milestone.getId()) && m.getCreatedAt().isBefore(milestone.getCreatedAt()))
                .anyMatch(m -> !"Released".equals(m.getStatus()));
        if (earlierUnreleased) {
            throw new ApiException("Please complete and release the previous milestone before funding this one.");
        }

        if (keyId == null || keyId.isBlank() || keySecret == null || keySecret.isBlank()
                || keyId.contains("your_") || keySecret.contains("your_")) {
            log.error("Razorpay keys are not configured in application.properties");
            throw new ApiException("Payment gateway is not configured. Please set Razorpay keys in application.properties.",
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }

        try {
            long amountInPaise = milestone.getAmount().multiply(BigDecimal.valueOf(100)).longValue();

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("amount", amountInPaise);
            requestBody.put("currency", "INR");
            requestBody.put("receipt", "hireflow_ms_" + milestoneId + "_" + Instant.now().toEpochMilli());

            requestBody.put("payment_capture", 1);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String auth = keyId + ":" + keySecret;
            headers.set("Authorization", "Basic " + Base64.getEncoder().encodeToString(auth.getBytes()));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response;
            try {
                response = restTemplate.postForEntity(RAZORPAY_ORDERS_URL, entity, Map.class);
            } catch (RestClientException e) {
                log.error("Razorpay order creation failed for milestone {}", milestoneId, e);
                throw new ApiException("Payment could not be initiated. Please try again.");
            }

            Map body = response.getBody();
            String razorpayOrderId = body != null ? String.valueOf(body.get("id")) : null;

            if (razorpayOrderId == null || razorpayOrderId.isBlank() || "null".equals(razorpayOrderId)) {
                log.error("Razorpay response did not contain an order id: {}", body);
                throw new ApiException("Razorpay did not return a valid order id.", HttpStatus.INTERNAL_SERVER_ERROR);
            }

            Payment payment = new Payment();
            payment.setRazorpayOrderId(razorpayOrderId);
            payment.setAmount(milestone.getAmount());
            payment.setCurrency("INR");
            payment.setStatus("Pending");
            payment.setMilestone(milestone);
            paymentRepository.save(payment);

            PaymentDTO.OrderResponse orderResponse = new PaymentDTO.OrderResponse();
            orderResponse.setRazorpayOrderId(razorpayOrderId);
            orderResponse.setAmount(amountInPaise);
            orderResponse.setCurrency("INR");
            return orderResponse;

        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to create payment order for milestone {}", milestoneId, e);
            throw new ApiException("Payment failed. Please try again.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Transactional
    public String verifyPayment(Long currentUserId, PaymentDTO.VerifyRequest dto) {
        String payload = dto.getRazorpayOrderId() + "|" + dto.getRazorpayPaymentId();
        String expectedSignature = computeHmacSha256(payload, keySecret);

        if (!expectedSignature.equals(dto.getRazorpaySignature())) {
            throw new ApiException("Payment verification failed. Invalid signature.");
        }

        Milestone milestone = milestoneRepository.findById(dto.getMilestoneId())
                .filter(m -> m.getProject().getClient().getId().equals(currentUserId))
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found."));

        paymentRepository.findByMilestoneIdAndRazorpayOrderId(dto.getMilestoneId(), dto.getRazorpayOrderId())
                .ifPresent(payment -> {
                    payment.setRazorpayPaymentId(dto.getRazorpayPaymentId());
                    payment.setRazorpaySignature(dto.getRazorpaySignature());
                    payment.setStatus("Verified");
                    paymentRepository.save(payment);
                });

        milestone.setStatus("Funded");
        milestoneRepository.save(milestone);

        eventPublisher.publish(new HireFlowEvent("payment.completed", currentUserId,
                milestone.getProject().getId(), milestone.getId())
                .put("amount", milestone.getAmount())
                .put("razorpayPaymentId", dto.getRazorpayPaymentId()));

        return "Payment verified. Milestone funded.";
    }

    private String computeHmacSha256(String data, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key.getBytes(), "HmacSHA256"));
            byte[] hash = mac.doFinal(data.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new ApiException("Failed to compute payment signature.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Transactional
    public void refundForMilestone(Milestone milestone) {
        Payment payment = paymentRepository
                .findTopByMilestoneIdAndStatusOrderByCreatedAtDesc(milestone.getId(), "Verified")
                .orElse(null);

        if (payment == null || payment.getRazorpayPaymentId() == null || payment.getRazorpayPaymentId().isBlank()) {
            log.warn("No verified payment found to refund for milestone {}", milestone.getId());
            return;
        }

        if (keyId == null || keyId.isBlank() || keySecret == null || keySecret.isBlank()
                || keyId.contains("your_") || keySecret.contains("your_")) {
            log.error("Razorpay keys are not configured; cannot process refund for milestone {}", milestone.getId());
            throw new ApiException("Payment gateway is not configured. Cannot process refund.",
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String auth = keyId + ":" + keySecret;
            headers.set("Authorization", "Basic " + Base64.getEncoder().encodeToString(auth.getBytes()));

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("speed", "normal");

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            String refundUrl = "https://api.razorpay.com/v1/payments/" + payment.getRazorpayPaymentId() + "/refund";

            restTemplate.postForEntity(refundUrl, entity, Map.class);

            payment.setStatus("Refunded");
            paymentRepository.save(payment);

            log.info("Refunded payment {} for milestone {}", payment.getRazorpayPaymentId(), milestone.getId());
        } catch (RestClientException e) {
            log.error("Razorpay refund failed for milestone {}: {}", milestone.getId(), e.getMessage());
            throw new ApiException("Refund could not be processed. Please try again or contact support.",
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
