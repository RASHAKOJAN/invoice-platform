package com.invoiceplatform.payment.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "invoice_id", nullable = false)
    private UUID invoiceId;

    @Column(name = "invoice_number", nullable = false)
    private String invoiceNumber;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false, length = 32)
    private String method;

    @Column(name = "paid_at", nullable = false)
    private Instant paidAt;

    public static Payment record(UUID invoiceId, String invoiceNumber, BigDecimal amount, String method) {
        Payment payment = new Payment();
        payment.id = UUID.randomUUID();
        payment.invoiceId = invoiceId;
        payment.invoiceNumber = invoiceNumber;
        payment.amount = amount;
        payment.method = method;
        payment.paidAt = Instant.now();
        return payment;
    }
}
