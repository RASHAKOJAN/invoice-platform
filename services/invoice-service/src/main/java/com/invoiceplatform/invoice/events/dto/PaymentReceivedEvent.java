package com.invoiceplatform.invoice.events.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Consumer-owned copy of the event published by payment-service on topic
 * "payment.received.v1". invoice-service only reads the fields it needs.
 */
public record PaymentReceivedEvent(
        UUID eventId,
        Instant occurredAt,
        UUID paymentId,
        UUID invoiceId,
        String invoiceNumber,
        BigDecimal amount
) {
}
