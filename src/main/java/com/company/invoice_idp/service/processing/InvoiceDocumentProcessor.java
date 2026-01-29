package com.company.invoice_idp.service.processing;

import org.springframework.stereotype.Component;

import com.company.invoice_idp.service.orchestrator.InvoiceProcessingOrchestrator;

@Component
public class InvoiceDocumentProcessor implements DocumentProcessor{

    private final InvoiceProcessingOrchestrator invoiceProcessingOrchestrator;

    public InvoiceDocumentProcessor(InvoiceProcessingOrchestrator invoiceProcessingOrchestrator){
        this.invoiceProcessingOrchestrator = invoiceProcessingOrchestrator;
    }

    @Override
    public void process(Long docId){
        invoiceProcessingOrchestrator.process(docId);
    }
    
}
