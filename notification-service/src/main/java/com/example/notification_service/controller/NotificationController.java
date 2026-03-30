package com.example.notification_service.controller;

import com.example.notification_service.dto.NotificationResponse;
import com.example.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    // GET /api/notifications?recipientId={recipientId}
    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getByRecipient(@RequestParam Long recipientId) {
        return ResponseEntity.ok(notificationService.getNotificationsByRecipient(recipientId));
    }

    // GET /api/notifications/reference?eventType=order.created&referenceId={id}
    @GetMapping("/reference")
    public ResponseEntity<List<NotificationResponse>> getByReference(
            @RequestParam String eventType,
            @RequestParam Long referenceId) {
        return ResponseEntity.ok(notificationService.getNotificationsByReference(eventType, referenceId));
    }
}
