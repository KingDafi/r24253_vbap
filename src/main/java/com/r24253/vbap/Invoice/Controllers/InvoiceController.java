package com.r24253.vbap.Invoice.Controllers;

import com.r24253.vbap.Invoice.Invoice;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    @GetMapping
    public List<Invoice> getInvoices() {
        return Arrays.asList(
                new Invoice("INV-2026-001", LocalDate.now().minusDays(10), LocalDate.now().plusDays(20), 1500.00, "PAID", null),
                new Invoice("INV-2026-002", LocalDate.now().minusDays(5), LocalDate.now().plusDays(25), 2750.50, "PENDING", null)
        );
    }

    @PostMapping
    public List<Invoice> createInvoices(@RequestBody(required = false) Invoice invoiceRequest) {
        List<Invoice> invoices = new ArrayList<>();

        for (int i = 1; i <= 3; i++) {
            invoices.add(new Invoice(
                    "INV-2026-00" + i,
                    LocalDate.now().minusDays(i * 2),
                    LocalDate.now().plusDays(i * 10),
                    1000.00 * i,
                    i % 2 == 0 ? "PAID" : "PENDING",
                    null
            ));
        }

        if (invoiceRequest != null) {
            invoices.add(invoiceRequest);
        }

        return invoices;
    }
}