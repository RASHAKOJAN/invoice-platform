package com.invoiceplatform.payment.repository;

import com.invoiceplatform.payment.domain.InvoiceRef;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InvoiceRefRepository extends JpaRepository<InvoiceRef, UUID> {
}
