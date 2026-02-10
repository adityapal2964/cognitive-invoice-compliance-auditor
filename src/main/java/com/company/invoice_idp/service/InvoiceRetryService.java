package com.company.invoice_idp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.invoice_idp.exception.InvalidInvoiceStateException;
import com.company.invoice_idp.model.Invoice;
import com.company.invoice_idp.model.InvoiceStatus;
import com.company.invoice_idp.repository.InvoiceRepository;

import io.micrometer.core.instrument.MeterRegistry;

@Service
public class InvoiceRetryService {
    private final InvoiceRepository invoiceRepository;
    private final MeterRegistry meterRegistry;

    public InvoiceRetryService(InvoiceRepository invoiceRepository,
        MeterRegistry meterRegistry
    ){
        this.invoiceRepository = invoiceRepository;
        this.meterRegistry= meterRegistry;
    }

    @Transactional
    public Invoice retry(Long invoiceId){
        meterRegistry.counter("document.processing.retries", "documentType","INVOICE").increment();
        Invoice invoice = invoiceRepository.findById(invoiceId).
            orElseThrow(()-> new RuntimeException("Invoice not found."));

        if(invoice.getStatus()!=InvoiceStatus.FAILED){
            throw new InvalidInvoiceStateException("Only failed invoices can be retried");
        }
        invoice.setStatus(InvoiceStatus.UPLOADED);
        invoice.setFailureReason(null);
        invoice.setFailedAt(null);
        invoice.setRetryCount(invoice.getRetryCount()+1);

        return invoiceRepository.save(invoice);
    }
}
