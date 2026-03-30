package com.example.order_service.event;

import com.example.order_service.model.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventPublisher {
    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.order}")
    private String orderExchange;

    @Value("${rabbitmq.routing-key.order-created}")
    private String orderCreatedRoutingKey;

    @Value("${rabbitmq.routing-key.order-cancelled}")
    private String orderCancelledRoutingKey;

    @Value("${rabbitmq.routing-key.order-shipped}")
    private String orderShippedRoutingKey;

    public void publishOrderCreated(Order order) {
        Map<String, Object> event = buildOrderEvent("order.created", order);
        publish(orderCreatedRoutingKey, event);
        log.info("Published order.created event for order ID: {}", order.getId());
    }

    public void publishOrderCancelled(Order order) {
        Map<String, Object> event = buildOrderEvent("order.cancelled", order);
        publish(orderCancelledRoutingKey, event);
        log.info("Published order.cancelled event for order ID: {}", order.getId());
    }

    public void publishOrderShipped(Order order) {
        Map<String, Object> event = buildOrderEvent("order.shipped", order);
        publish(orderShippedRoutingKey, event);
        log.info("Published order.shipped event for order ID: {}", order.getId());
    }

    private void publish(String routingKey, Map<String, Object> event) {
        rabbitTemplate.convertAndSend(orderExchange, routingKey, event);
    }

    private Map<String, Object> buildOrderEvent(String eventType, Order order) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", eventType);
        event.put("orderId", order.getId().toString());
        event.put("customerId", order.getCustomerId().toString());
        event.put("status", order.getStatus().name());
        event.put("totalAmount", order.getTotalAmount());
        event.put("currency", order.getCurrency());
        event.put("occurredAt", LocalDateTime.now().toString());
        event.put("items", order.getItems().stream().map(item -> {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("productId", item.getProductId().toString());
            itemMap.put("productName", item.getProductName());
            itemMap.put("quantity", item.getQuantity());
            itemMap.put("unitPrice", item.getUnitPrice());
            itemMap.put("subtotal", item.getSubtotal());
            return itemMap;
        }).collect(Collectors.toList()));
        return event;
    }
}
