package com.r24253.vbap.invoice;

import com.r24253.vbap.invoice.dto.InvoiceRequest;
import com.r24253.vbap.invoice.dto.InvoiceResponse;
import com.r24253.vbap.dto.PageResponse;
import com.r24253.vbap.security.Requester;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/invoices")
@Tag(name = "Invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping
    public PageResponse<InvoiceResponse> findAll(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return invoiceService.findAll(Requester.from(jwt), page, size);
    }

    @GetMapping("/{id}")
    public InvoiceResponse findById(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                    @PathVariable Long id) {
        return invoiceService.findById(Requester.from(jwt), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public InvoiceResponse create(@Valid @RequestBody InvoiceRequest request) {
        return invoiceService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public InvoiceResponse update(@PathVariable Long id, @Valid @RequestBody InvoiceRequest request) {
        return invoiceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        invoiceService.delete(id);
    }

    @PutMapping("/{id}/users/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public InvoiceResponse assignUser(@PathVariable Long id, @PathVariable Long userId) {
        return invoiceService.assignUser(id, userId);
    }

    @DeleteMapping("/{id}/users/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void unassignUser(@PathVariable Long id, @PathVariable Long userId) {
        invoiceService.unassignUser(id, userId);
    }
}
