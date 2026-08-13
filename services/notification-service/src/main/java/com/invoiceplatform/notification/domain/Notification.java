package com.invoiceplatform.notification.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false)
    private String recipient;

    @Column(nullable = false, length = 32)
    private String channel;

    @Column(name = "event_type", nullable = false, length = 64)
    private String eventType;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Column(name = "related_invoice")
    private String relatedInvoice;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt;

    public static Notification create(String recipient, String channel, String eventType,
                                       String subject, String body, String relatedInvoice) {
        Notification notification = new Notification();
        notification.id = UUID.randomUUID();
        notification.recipient = recipient;
        notification.channel = channel;
        notification.eventType = eventType;
        notification.subject = subject;
        notification.body = body;
        notification.relatedInvoice = relatedInvoice;
        notification.sentAt = Instant.now();
        return notification;
    }
}
