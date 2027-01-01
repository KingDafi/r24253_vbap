package com.r24253.vbap.invoice.dto;

import com.r24253.vbap.invoice.Invoice;
import com.r24253.vbap.invoice.InvoiceStatus;
import com.r24253.vbap.user.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record InvoiceResponse(Long id, String invoiceNumber, LocalDate issueDate, LocalDate dueDate,
                              BigDecimal totalAmount, InvoiceStatus status, String comment,
                              List<Long> userIds) {

    /** When onlyUserId is given, the ids of other assigned users are not disclosed. */
    public static InvoiceResponse from(Invoice invoice, Long onlyUserId) {
        List<Long> userIds = invoice.getUsers().stream()
                .map(User::getId)
                .filter(id -> onlyUserId == null || onlyUserId.equals(id))
                .sorted()
                .toList();
        return new InvoiceResponse(invoice.getId(), invoice.getInvoiceNumber(), invoice.getIssueDate(),
                invoice.getDueDate(), invoice.getTotalAmount(), invoice.getStatus(), invoice.getComment(),
                userIds);
    }
}
