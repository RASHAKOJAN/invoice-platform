package com.invoiceplatform.notification.events.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentReceivedEvent(
        UUID eventId,
        Instant occurredAt,
        UUID paymentId,
        UUID invoiceId,
        String invoiceNumber,
        BigDecimal amount
) {
}
