package com.example.notification_service.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotificationResponse {
    private Long id;
    private Long recipientId;
    private String recipientContact;
    private String channel;
    private String status;
    private String eventType;
    private Long referenceId;
    private String failureReason;
    private int retryCount;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
}
