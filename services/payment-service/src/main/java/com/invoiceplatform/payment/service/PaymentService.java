package com.invoiceplatform.payment.service;

import com.invoiceplatform.payment.domain.InvoiceRef;
import com.invoiceplatform.payment.domain.Payment;
import com.invoiceplatform.payment.events.PaymentEventPublisher;
import com.invoiceplatform.payment.repository.InvoiceRefRepository;
import com.invoiceplatform.payment.repository.PaymentRepository;
import com.invoiceplatform.payment.web.dto.RecordPaymentRequest;
import com.invoiceplatform.payment.web.exception.InvoiceUnknownException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRefRepository invoiceRefRepository;
    private final PaymentEventPublisher eventPublisher;

    @Transactional
    public Payment recordPayment(RecordPaymentRequest request) {
        InvoiceRef invoiceRef = invoiceRefRepository.findById(request.invoiceId())
                .orElseThrow(() -> new InvoiceUnknownException(request.invoiceId()));

        Payment payment = Payment.record(invoiceRef.getInvoiceId(), invoiceRef.getInvoiceNumber(),
                request.amount(), request.method());
        Payment saved = paymentRepository.save(payment);
        eventPublisher.publishPaymentReceived(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Payment> listByInvoice(UUID invoiceId) {
        return paymentRepository.findByInvoiceId(invoiceId);
    }

    @Transactional(readOnly = true)
    public List<Payment> listAll() {
        return paymentRepository.findAll();
    }
}
