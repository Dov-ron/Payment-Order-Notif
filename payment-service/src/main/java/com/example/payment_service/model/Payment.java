package com.example.payment_service.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Reference ID from Order Service — no FK constraint across services
    @Column(name = "order_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private Long orderId;

    @Column(name = "customer_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private Long customerId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 20)
    private PaymentMethod paymentMethod;

    // Transaction ID from external payment gateway (e.g. Stripe, Midtrans)
    @Column(name = "gateway_ref")
    private String gatewayRef;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum PaymentStatus {
        PENDING, PROCESSING, PAID, FAILED
    }

    public enum PaymentMethod {
        BANK_TRANSFER, CREDIT_CARD, E_WALLET, VIRTUAL_ACCOUNT
    }
}
