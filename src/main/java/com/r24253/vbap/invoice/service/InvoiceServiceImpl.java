package com.r24253.vbap.invoice.service;

import com.r24253.vbap.invoice.InvoiceRepository;
import com.r24253.vbap.user.UserRepository;
import com.r24253.vbap.invoice.dto.InvoiceRequest;
import com.r24253.vbap.invoice.dto.InvoiceResponse;
import com.r24253.vbap.dto.PageResponse;
import com.r24253.vbap.invoice.Invoice;
import com.r24253.vbap.user.User;
import com.r24253.vbap.exception.ConflictException;
import com.r24253.vbap.exception.ResourceNotFoundException;
import com.r24253.vbap.security.Requester;
import com.r24253.vbap.invoice.InvoiceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoices;
    private final UserRepository users;

    public InvoiceServiceImpl(InvoiceRepository invoices, UserRepository users) {
        this.invoices = invoices;
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<InvoiceResponse> findAll(Requester requester, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        Page<Invoice> result = requester.admin()
                ? invoices.findAll(pageable)
                : invoices.findByUsersId(requester.id(), pageable);
        return PageResponse.from(result, invoice -> toResponse(invoice, requester));
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse findById(Requester requester, Long id) {
        Invoice invoice = get(id);
        if (!requester.admin()
                && invoice.getUsers().stream().noneMatch(user -> user.getId().equals(requester.id()))) {
            throw new AccessDeniedException("Invoice belongs to another user");
        }
        return toResponse(invoice, requester);
    }

    @Override
    public InvoiceResponse create(InvoiceRequest request) {
        if (invoices.existsByInvoiceNumber(request.invoiceNumber())) {
            throw new ConflictException("Invoice number already exists");
        }
        Invoice invoice = new Invoice();
        apply(request, invoice);
        return InvoiceResponse.from(invoices.save(invoice), null);
    }

    @Override
    public InvoiceResponse update(Long id, InvoiceRequest request) {
        Invoice invoice = get(id);
        if (invoices.existsByInvoiceNumberAndIdNot(request.invoiceNumber(), id)) {
            throw new ConflictException("Invoice number already exists");
        }
        apply(request, invoice);
        return InvoiceResponse.from(invoice, null);
    }

    @Override
    public void delete(Long id) {
        Invoice invoice = get(id);
        // User owns the relationship, so the links have to be removed from that side.
        List.copyOf(invoice.getUsers()).forEach(user -> user.unassignInvoice(invoice));
        invoices.delete(invoice);
    }

    @Override
    public InvoiceResponse assignUser(Long invoiceId, Long userId) {
        Invoice invoice = get(invoiceId);
        getUser(userId).assignInvoice(invoice);
        return InvoiceResponse.from(invoice, null);
    }

    @Override
    public void unassignUser(Long invoiceId, Long userId) {
        Invoice invoice = get(invoiceId);
        getUser(userId).unassignInvoice(invoice);
    }

    private Invoice get(Long id) {
        return invoices.findById(id).orElseThrow(() -> new ResourceNotFoundException("Invoice", id));
    }

    private User getUser(Long id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private InvoiceResponse toResponse(Invoice invoice, Requester requester) {
        return InvoiceResponse.from(invoice, requester.admin() ? null : requester.id());
    }

    private void apply(InvoiceRequest request, Invoice invoice) {
        invoice.setInvoiceNumber(request.invoiceNumber());
        invoice.setIssueDate(request.issueDate());
        invoice.setDueDate(request.dueDate());
        invoice.setTotalAmount(request.totalAmount());
        invoice.setStatus(request.status());
        invoice.setComment(request.comment());
    }
}
