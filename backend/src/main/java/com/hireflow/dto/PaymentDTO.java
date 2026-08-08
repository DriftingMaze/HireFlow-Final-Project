package com.hireflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

public class PaymentDTO {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class OrderResponse {
        private String razorpayOrderId;
        private long amount;
        private String currency = "INR";
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
    public static class VerifyRequest {
        @NotNull(message = "Milestone id is required")
        private Long milestoneId;

        @NotBlank(message = "Razorpay order id is required")
        private String razorpayOrderId;

        @NotBlank(message = "Razorpay payment id is required")
        private String razorpayPaymentId;

        @NotBlank(message = "Razorpay signature is required")
        private String razorpaySignature;
    }
}
