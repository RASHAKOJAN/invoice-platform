package com.invoiceplatform.invoice.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record CreateInvoiceRequest(
        @NotBlank String customerName,
        @NotBlank @Email String customerEmail,
        @NotBlank String currency,
        @NotNull @FutureOrPresent LocalDate dueDate,
        @NotEmpty List<@Valid InvoiceLineItemRequest> lineItems
) {
}
