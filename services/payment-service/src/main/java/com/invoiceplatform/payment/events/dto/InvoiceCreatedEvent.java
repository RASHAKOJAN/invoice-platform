package com.invoiceplatform.payment.events.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Consumer-owned copy of the event published by invoice-service. */
public record InvoiceCreatedEvent(
        UUID eventId,
        Instant occurredAt,
        UUID invoiceId,
        String invoiceNumber,
        String customerName,
        String customerEmail,
        BigDecimal totalAmount,
        String currency
) {
}
