package com.company.invoice_idp.service;


import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.company.invoice_idp.service.orchestrator.InvoiceProcessingOrchestrator;

@Service
public class AsyncDocumentProcessingService {
    

    private final InvoiceProcessingOrchestrator orchestrator;

    public AsyncDocumentProcessingService(InvoiceProcessingOrchestrator orchestrator){
        this.orchestrator = orchestrator;
    }

    @Async
    public void processAsync(long documentId){
        orchestrator.process(documentId);
    }
}
