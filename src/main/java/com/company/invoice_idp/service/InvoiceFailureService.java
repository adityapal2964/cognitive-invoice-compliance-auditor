package com.company.invoice_idp.service;

import java.time.LocalDateTime;

import com.company.invoice_idp.model.Invoice;
import com.company.invoice_idp.model.InvoiceStatus;
import com.company.invoice_idp.repository.InvoiceRepository;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;

@Service
public class InvoiceFailureService {
    
    private final InvoiceRepository invoiceRepository;

    public InvoiceFailureService(InvoiceRepository invoiceRepository){
        this.invoiceRepository = invoiceRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailure(Invoice invoice, String reason){
        invoice.setStatus(InvoiceStatus.FAILED);
        invoice.setFailureReason(reason);
        invoice.setFailedAt(LocalDateTime.now());

        invoiceRepository.save(invoice);
    }
}
