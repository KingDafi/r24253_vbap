package com.r24253.vbap.invoice;

import com.r24253.vbap.invoice.dto.InvoiceRequest;
import com.r24253.vbap.invoice.dto.InvoiceResponse;
import com.r24253.vbap.dto.PageResponse;
import com.r24253.vbap.security.Requester;

public interface InvoiceService {
    PageResponse<InvoiceResponse> findAll(Requester requester, int page, int size);

    InvoiceResponse findById(Requester requester, Long id);

    InvoiceResponse create(InvoiceRequest request);

    InvoiceResponse update(Long id, InvoiceRequest request);

    void delete(Long id);

    InvoiceResponse assignUser(Long invoiceId, Long userId);

    void unassignUser(Long invoiceId, Long userId);
}
