package com.example.notification_service.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderShippedEvent {
    private String eventType;
    private String orderId;
    private String customerId;
    private String status;
    private BigDecimal totalAmount;
    private String currency;
    private String occurredAt;
}
