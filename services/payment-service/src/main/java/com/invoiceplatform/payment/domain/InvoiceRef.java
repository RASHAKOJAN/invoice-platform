package com.invoiceplatform.payment.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Local, eventually-consistent read-model of an invoice, materialized from
 * InvoiceCreatedEvent. This is what lets payment-service validate a payment
 * without a synchronous call to invoice-service.
 */
@Entity
@Table(name = "invoice_refs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceRef {

    @Id
    @Column(name = "invoice_id", nullable = false, updatable = false)
    private UUID invoiceId;

    @Column(name = "invoice_number", nullable = false)
    private String invoiceNumber;

    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
