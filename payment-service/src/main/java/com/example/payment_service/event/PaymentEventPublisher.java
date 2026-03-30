package com.example.payment_service.event;

import com.example.payment_service.model.Payment;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventPublisher {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.payment}")
    private String paymentExchange;

    @Value("${rabbitmq.routing-key.payment-paid}")
    private String paymentPaidRoutingKey;

    @Value("${rabbitmq.routing-key.payment-failed}")
    private String paymentFailedRoutingKey;

    public void publishPaymentPaid(Payment payment) {
        Map<String, Object> event = buildPaymentEvent("payment.paid", payment);
        rabbitTemplate.convertAndSend(paymentExchange, paymentPaidRoutingKey, event);
        log.info("Published payment.paid event for order ID: {}", payment.getOrderId());
    }

    public void publishPaymentFailed(Payment payment) {
        Map<String, Object> event = buildPaymentEvent("payment.failed", payment);
        rabbitTemplate.convertAndSend(paymentExchange, paymentFailedRoutingKey, event);
        log.info("Published payment.failed event for order ID: {}", payment.getOrderId());
    }

    private Map<String, Object> buildPaymentEvent(String eventType, Payment payment) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", eventType);
        event.put("paymentId", payment.getId().toString());
        event.put("orderId", payment.getOrderId().toString());
        event.put("customerId", payment.getCustomerId().toString());
        event.put("amount", payment.getAmount());
        event.put("currency", payment.getCurrency());
        event.put("status", payment.getStatus().name());
        event.put("paymentMethod", payment.getPaymentMethod() != null ? payment.getPaymentMethod().name() : null);
        event.put("gatewayRef", payment.getGatewayRef());
        event.put("failureReason", payment.getFailureReason());
        event.put("occurredAt", LocalDateTime.now().toString());
        return event;
    }
}
