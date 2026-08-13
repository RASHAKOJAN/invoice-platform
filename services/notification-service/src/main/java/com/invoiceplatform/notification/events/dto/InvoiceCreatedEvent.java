package com.invoiceplatform.notification.events.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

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
