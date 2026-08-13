package com.invoiceplatform.payment.events;

import com.invoiceplatform.payment.domain.Payment;
import com.invoiceplatform.payment.events.dto.PaymentReceivedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.payment-received}")
    private String paymentReceivedTopic;

    public void publishPaymentReceived(Payment payment) {
        PaymentReceivedEvent event = PaymentReceivedEvent.of(
                payment.getId(), payment.getInvoiceId(), payment.getInvoiceNumber(), payment.getAmount());
        log.info("Publishing PaymentReceivedEvent for invoice {}", payment.getInvoiceNumber());
        kafkaTemplate.send(paymentReceivedTopic, payment.getInvoiceId().toString(), event);
    }
}
