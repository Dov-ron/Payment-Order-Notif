package com.example.notification_service.service;

import com.example.notification_service.dto.NotificationResponse;
import com.example.notification_service.model.Notification;
import com.example.notification_service.model.NotificationTemplate;
import com.example.notification_service.repository.NotificationRepository;
import com.example.notification_service.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private NotificationTemplateRepository templateRepository;
    @Autowired
    private EmailSenderService emailSenderService;

    @Transactional
    public void sendNotification(
            Long recipientId,
            String recipientContact,
            Notification.Channel channel,
            String eventType,
            Long referenceId,
            Map<String, String> placeholders
    ) {
        // Build template name, e.g. "order.created.email"
        String templateName = eventType + "." + channel.name().toLowerCase();
        Optional<NotificationTemplate> templateOpt = templateRepository
                .findByNameAndIsActiveTrue(templateName);

        Notification notification = Notification.builder()
                .recipientId(recipientId)
                .recipientContact(recipientContact)
                .channel(channel)
                .status(Notification.NotificationStatus.PENDING)
                .eventType(eventType)
                .referenceId(referenceId)
                .template(templateOpt.orElse(null))
                .build();

        try {
            if (channel == Notification.Channel.EMAIL) {
                String subject = templateOpt.map(t -> renderTemplate(t.getSubject(), placeholders))
                        .orElse("Notification from Example Store");
                String body = templateOpt.map(t -> renderTemplate(t.getBodyTemplate(), placeholders))
                        .orElse(buildFallbackBody(eventType, placeholders));

                emailSenderService.send(recipientContact, subject, body);
            }
            // Add SMS/PUSH providers here in the future

            notification.setStatus(Notification.NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
            log.info("Notification sent — event: {}, recipient: {}", eventType, recipientContact);

        } catch (Exception e) {
            notification.setStatus(Notification.NotificationStatus.FAILED);
            notification.setFailureReason(e.getMessage());
            notification.setRetryCount(notification.getRetryCount() + 1);
            log.error("Notification failed — event: {}, reason: {}", eventType, e.getMessage());
        }

        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsByRecipient(Long recipientId) {
        return notificationRepository.findByRecipientId(recipientId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsByReference(String eventType, Long referenceId) {
        return notificationRepository.findByEventTypeAndReferenceId(eventType, referenceId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Replaces {{key}} placeholders in a template string with values from the map.
     */
    private String renderTemplate(String template, Map<String, String> placeholders) {
        if (template == null) return "";
        String result = template;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue() != null ? entry.getValue() : "");
        }
        return result;
    }

    private String buildFallbackBody(String eventType, Map<String, String> placeholders) {
        return "Event: " + eventType + "\n" +
                placeholders.entrySet().stream()
                        .map(e -> e.getKey() + ": " + e.getValue())
                        .collect(Collectors.joining("\n"));
    }

    public NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .recipientId(n.getRecipientId())
                .recipientContact(n.getRecipientContact())
                .channel(n.getChannel().name())
                .status(n.getStatus().name())
                .eventType(n.getEventType())
                .referenceId(n.getReferenceId())
                .failureReason(n.getFailureReason())
                .retryCount(n.getRetryCount())
                .sentAt(n.getSentAt())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
