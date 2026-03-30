package com.example.payment_service.event;

import com.example.payment_service.dto.OrderCreatedEvent;
import com.example.payment_service.model.Payment;
import com.example.payment_service.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    @Autowired
    private PaymentRepository paymentRepository;

    @RabbitListener(queues = "${rabbitmq.queue.order-created}")
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received order.created event for order ID: {}", event.getOrderId());

        // Avoid duplicate payment records if message is redelivered
        boolean alreadyExists = paymentRepository
                .findByOrderId(Long.valueOf(event.getOrderId()))
                .isPresent();

        if (alreadyExists) {
            log.warn("Payment already exists for order ID: {} — skipping", event.getOrderId());
            return;
        }

        Payment payment = Payment.builder()
                .orderId(Long.valueOf(event.getOrderId()))
                .customerId(Long.valueOf(event.getCustomerId()))
                .amount(event.getTotalAmount())
                .currency(event.getCurrency())
                .status(Payment.PaymentStatus.PENDING)
                .build();

        paymentRepository.save(payment);
        log.info("Created PENDING payment for order ID: {}", event.getOrderId());
    }
}
