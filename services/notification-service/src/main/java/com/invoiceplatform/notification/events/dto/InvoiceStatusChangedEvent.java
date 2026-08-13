package com.invoiceplatform.notification.events.dto;

import java.time.Instant;
import java.util.UUID;

public record InvoiceStatusChangedEvent(
        UUID eventId,
        Instant occurredAt,
        UUID invoiceId,
        String invoiceNumber,
        String previousStatus,
        String newStatus
) {
}
