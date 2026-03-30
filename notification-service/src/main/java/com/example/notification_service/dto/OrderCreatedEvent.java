package com.example.notification_service.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class OrderCreatedEvent {
    private String eventType;
    private String orderId;
    private String customerId;
    private String status;
    private BigDecimal totalAmount;
    private String currency;
    private String occurredAt;
    private List<Map<String, Object>> items;
}
