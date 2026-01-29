package com.company.invoice_idp.service.processing;

import org.springframework.stereotype.Component;
import com.company.invoice_idp.model.DocumentType;

@Component
public class InvoiceProcessorRouter {
    private final InvoiceDocumentProcessor invoiceDocumentProcessor;

    public InvoiceProcessorRouter(InvoiceDocumentProcessor invoiceDocumentProcessor){
        this.invoiceDocumentProcessor = invoiceDocumentProcessor;
    }

    public DocumentProcessor route(DocumentType doctype){
        if(doctype == DocumentType.INVOICE){
            return invoiceDocumentProcessor;
        }
        throw new UnsupportedOperationException("No process available for document type : "+ doctype);
    }
}
