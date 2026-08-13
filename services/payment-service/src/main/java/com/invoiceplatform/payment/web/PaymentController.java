package com.invoiceplatform.payment.web;

import com.invoiceplatform.payment.domain.Payment;
import com.invoiceplatform.payment.service.PaymentService;
import com.invoiceplatform.payment.web.dto.PaymentResponse;
import com.invoiceplatform.payment.web.dto.RecordPaymentRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Record payments against invoices")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> recordPayment(@Valid @RequestBody RecordPaymentRequest request) {
        Payment payment = paymentService.recordPayment(request);
        return ResponseEntity.created(URI.create("/api/v1/payments/" + payment.getId()))
                .body(PaymentResponse.from(payment));
    }

    @GetMapping
    public List<PaymentResponse> listPayments(@RequestParam(required = false) UUID invoiceId) {
        List<Payment> payments = invoiceId != null
                ? paymentService.listByInvoice(invoiceId)
                : paymentService.listAll();
        return payments.stream().map(PaymentResponse::from).toList();
    }

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("payment-service is up");
    }
}
