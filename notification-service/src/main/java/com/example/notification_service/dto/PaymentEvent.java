package com.example.notification_service.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaymentEvent {
    private String eventType;
    private String paymentId;
    private String orderId;
    private String customerId;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String paymentMethod;
    private String gatewayRef;
    private String failureReason;
    private String occurredAt;
}
