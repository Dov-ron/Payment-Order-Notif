package com.example.notification_service.event;

import com.example.notification_service.dto.OrderCreatedEvent;
import com.example.notification_service.dto.OrderShippedEvent;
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
public class OrderEventListener {
    @Autowired
    private NotificationService notificationService;

    @RabbitListener(queues = "${rabbitmq.queue.order-created}")
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received order.created event for order ID: {}", event.getOrderId());

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("orderId", event.getOrderId());
        placeholders.put("customerId", event.getCustomerId());
        placeholders.put("totalAmount", event.getTotalAmount().toPlainString());
        placeholders.put("currency", event.getCurrency());
        placeholders.put("status", event.getStatus());

        // In a real system, look up the customer's email from a customer service or user store.
        // Here we use a placeholder contact for demonstration.
        String recipientContact = resolveCustomerEmail(event.getCustomerId());

        notificationService.sendNotification(
                Long.valueOf(event.getCustomerId()),
                recipientContact,
                Notification.Channel.EMAIL,
                "order.created",
                Long.valueOf(event.getOrderId()),
                placeholders
        );
    }

    @RabbitListener(queues = "${rabbitmq.queue.order-shipped}")
    public void handleOrderShipped(OrderShippedEvent event) {
        log.info("Received order.shipped event for order ID: {}", event.getOrderId());

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("orderId", event.getOrderId());
        placeholders.put("customerId", event.getCustomerId());
        placeholders.put("totalAmount", event.getTotalAmount().toPlainString());
        placeholders.put("currency", event.getCurrency());

        String recipientContact = resolveCustomerEmail(event.getCustomerId());

        notificationService.sendNotification(
                Long.valueOf(event.getCustomerId()),
                recipientContact,
                Notification.Channel.EMAIL,
                "order.shipped",
                Long.valueOf(event.getOrderId()),
                placeholders
        );
    }

    /**
     * Placeholder — replace with a real call to a customer/user service or a local cache.
     */
    private String resolveCustomerEmail(String customerId) {
        return "customer+" + customerId + "@example.com";
    }
}
