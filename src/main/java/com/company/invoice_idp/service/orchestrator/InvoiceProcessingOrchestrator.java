package com.company.invoice_idp.service.orchestrator;

import org.springframework.stereotype.Service;

import com.company.invoice_idp.exception.InvoiceValidationException;
import com.company.invoice_idp.model.Invoice;
import com.company.invoice_idp.model.InvoiceStatus;
import com.company.invoice_idp.model.dto.ExtractionResult;
import com.company.invoice_idp.repository.InvoiceRepository;
import com.company.invoice_idp.service.extraction.InvoiceExtractionService;
import com.company.invoice_idp.service.validation.InvoiceValidationService;
import com.company.invoice_idp.service.validation.InvoiceValidator;

import jakarta.transaction.Transactional;

@Service
public class InvoiceProcessingOrchestrator {
    private final InvoiceRepository invoiceRepository;
    private final InvoiceValidationService validationService;
    private final InvoiceExtractionService extractionService;

    public InvoiceProcessingOrchestrator(
        InvoiceRepository invoiceRepository,
        InvoiceValidationService validationService,
        InvoiceExtractionService extractionService){
        this.invoiceRepository = invoiceRepository;
        this.validationService = validationService;
        this.extractionService = extractionService;
    }
    @Transactional
    public void process(Long invoiceId){
        Invoice invoice = invoiceRepository.findById(invoiceId)
                            .orElseThrow(()-> new RuntimeException("Invoice not found."));


        try {
             
            // 1. Validate invoice
            validationService.validate(invoice);

            //2. Move to processing state
            invoice.setStatus(InvoiceStatus.PROCESSING);
            invoiceRepository.save(invoice);
            
            // 3.Extraction
            ExtractionResult result = extractionService.extract(invoice.getFilePath());

            // 4 Populate fiels
            invoice.setInvoiceNumber(result.getInvoiceNumber());
            invoice.setVendorName(result.getVendorName());
            invoice.setTotalAmount(result.getTotalAmount());
            
            // 5. Mark process success
            invoice.setStatus(InvoiceStatus.PROCESSED);
            invoiceRepository.save(invoice);
        } catch (InvoiceValidationException e) {
            throw e;
        }catch(Exception e){
            // an error occured -> Failed
            invoice.setStatus(InvoiceStatus.FAILED);
            invoiceRepository.save(invoice);
            throw e;
        }
    }
}
