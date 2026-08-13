package com.invoiceplatform.notification.service;

import com.invoiceplatform.notification.domain.Notification;
import com.invoiceplatform.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Stands in for a real email/SMS provider (e.g. SES, Twilio). For this
 * portfolio project it just logs and persists an auditable record — swapping
 * in a real provider only touches this class.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationSender {

    private final NotificationRepository notificationRepository;

    @Transactional
    public void send(String recipient, String eventType, String subject, String body, String relatedInvoice) {
        log.info("[SIMULATED EMAIL] to={} subject=\"{}\"", recipient, subject);
        Notification notification = Notification.create(recipient, "EMAIL", eventType, subject, body, relatedInvoice);
        notificationRepository.save(notification);
    }
}
