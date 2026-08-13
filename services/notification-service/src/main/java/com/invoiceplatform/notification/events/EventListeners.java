package com.invoiceplatform.notification.events;

import com.invoiceplatform.notification.events.dto.InvoiceCreatedEvent;
import com.invoiceplatform.notification.events.dto.InvoiceStatusChangedEvent;
import com.invoiceplatform.notification.events.dto.PaymentReceivedEvent;
import com.invoiceplatform.notification.service.NotificationSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventListeners {

    private final NotificationSender notificationSender;

    @KafkaListener(topics = "${app.kafka.topics.invoice-created}",
            containerFactory = "invoiceCreatedListenerFactory")
    public void onInvoiceCreated(InvoiceCreatedEvent event) {
        String subject = "Invoice " + event.invoiceNumber() + " for " + event.totalAmount() + " " + event.currency();
        String body = "Hi " + event.customerName() + ", your invoice " + event.invoiceNumber()
                + " has been issued. Total due: " + event.totalAmount() + " " + event.currency() + ".";
        notificationSender.send(event.customerEmail(), "InvoiceCreated", subject, body, event.invoiceNumber());
    }

    @KafkaListener(topics = "${app.kafka.topics.invoice-status-changed}",
            containerFactory = "invoiceStatusChangedListenerFactory")
    public void onInvoiceStatusChanged(InvoiceStatusChangedEvent event) {
        String subject = "Invoice " + event.invoiceNumber() + " is now " + event.newStatus();
        String body = "Invoice " + event.invoiceNumber() + " changed status from "
                + event.previousStatus() + " to " + event.newStatus() + ".";
        // In a real system we'd resolve the customer's email from a local read-model,
        // same pattern as payment-service's InvoiceRef. Kept simple here.
        notificationSender.send("customer-of-" + event.invoiceNumber() + "@example.com",
                "InvoiceStatusChanged", subject, body, event.invoiceNumber());
    }

    @KafkaListener(topics = "${app.kafka.topics.payment-received}",
            containerFactory = "paymentReceivedListenerFactory")
    public void onPaymentReceived(PaymentReceivedEvent event) {
        BigDecimal amount = event.amount();
        String subject = "Payment received for invoice " + event.invoiceNumber();
        String body = "We received a payment of " + amount + " for invoice " + event.invoiceNumber() + ". Thank you!";
        notificationSender.send("customer-of-" + event.invoiceNumber() + "@example.com",
                "PaymentReceived", subject, body, event.invoiceNumber());
    }
}
