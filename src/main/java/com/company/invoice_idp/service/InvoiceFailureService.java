package com.company.invoice_idp.service;

import java.time.LocalDateTime;

import com.company.invoice_idp.model.FailureReason;
import com.company.invoice_idp.model.Invoice;
import com.company.invoice_idp.model.InvoiceStatus;
import com.company.invoice_idp.repository.InvoiceRepository;


import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

@Service
public class InvoiceFailureService {
    
    private final InvoiceRepository invoiceRepository;
    private final MeterRegistry meterRegistry;

    public InvoiceFailureService(InvoiceRepository invoiceRepository,
        MeterRegistry meterRegistry
    ){
        this.invoiceRepository = invoiceRepository;
        this.meterRegistry= meterRegistry;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailure(Invoice invoice, FailureReason reason, String detailedReason){
        invoice.setStatus(InvoiceStatus.FAILED);
        invoice.setFailureReason(detailedReason);
        invoice.setFailedAt(LocalDateTime.now());

        invoiceRepository.save(invoice);
        meterRegistry.counter(
            "document.processing.failures", "documentType","INVOICE","reason", reason.name()).increment();
    }
}
