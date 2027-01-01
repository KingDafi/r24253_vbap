package com.r24253.vbap.invoice.dto;

import com.r24253.vbap.invoice.InvoiceStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceRequest(
        @NotBlank @Size(max = 255) String invoiceNumber,
        @NotNull LocalDate issueDate,
        @NotNull LocalDate dueDate,
        @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal totalAmount,
        @NotNull InvoiceStatus status,
        @Size(max = 1000) String comment) {

    @Schema(hidden = true)
    @AssertTrue(message = "dueDate must not be before issueDate")
    public boolean isDueDateValid() {
        return issueDate == null || dueDate == null || !dueDate.isBefore(issueDate);
    }
}
