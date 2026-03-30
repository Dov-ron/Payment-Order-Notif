package com.example.notification_service.event;

import com.example.notification_service.dto.PaymentEvent;
import com.example.notification_service.model.Notification;
import com.example.notification_service.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventListener {

    @Autowired
    private NotificationService notificationService;

    @RabbitListener(queues = "${rabbitmq.queue.payment-paid}")
    public void handlePaymentPaid(PaymentEvent event) {
        log.info("Received payment.paid event for order ID: {}", event.getOrderId());

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("orderId", event.getOrderId());
        placeholders.put("paymentId", event.getPaymentId());
        placeholders.put("amount", event.getAmount().toPlainString());
        placeholders.put("currency", event.getCurrency());
        placeholders.put("paymentMethod", event.getPaymentMethod());
        placeholders.put("gatewayRef", event.getGatewayRef());

        String recipientContact = resolveCustomerEmail(event.getCustomerId());

        notificationService.sendNotification(
                Long.valueOf(event.getCustomerId()),
                recipientContact,
                Notification.Channel.EMAIL,
                "payment.paid",
                Long.valueOf(event.getOrderId()),
                placeholders
        );
    }

    @RabbitListener(queues = "${rabbitmq.queue.payment-failed}")
    public void handlePaymentFailed(PaymentEvent event) {
        log.info("Received payment.failed event for order ID: {}", event.getOrderId());

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("orderId", event.getOrderId());
        placeholders.put("paymentId", event.getPaymentId());
        placeholders.put("amount", event.getAmount().toPlainString());
        placeholders.put("currency", event.getCurrency());
        placeholders.put("failureReason", event.getFailureReason() != null ? event.getFailureReason() : "Unknown reason");

        String recipientContact = resolveCustomerEmail(event.getCustomerId());

        notificationService.sendNotification(
                Long.valueOf(event.getCustomerId()),
                recipientContact,
                Notification.Channel.EMAIL,
                "payment.failed",
                Long.valueOf(event.getOrderId()),
                placeholders
        );
    }

    private String resolveCustomerEmail(String customerId) {
        return "customer+" + customerId + "@example.com";
    }
}
