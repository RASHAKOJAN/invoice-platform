package com.invoiceplatform.payment.events.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Published by payment-service on topic "payment.received.v1". */
public record PaymentReceivedEvent(
        UUID eventId,
        Instant occurredAt,
        UUID paymentId,
        UUID invoiceId,
        String invoiceNumber,
        BigDecimal amount
) {
    public static PaymentReceivedEvent of(UUID paymentId, UUID invoiceId, String invoiceNumber, BigDecimal amount) {
        return new PaymentReceivedEvent(UUID.randomUUID(), Instant.now(), paymentId, invoiceId, invoiceNumber, amount);
    }
}
