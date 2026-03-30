package com.example.payment_service.dto;

import com.example.payment_service.model.Payment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProcessPaymentRequest {
    @NotNull(message = "Payment method is required")
    private Payment.PaymentMethod paymentMethod;

    @NotBlank(message = "Gateway reference is required")
    private String gatewayRef;
}
