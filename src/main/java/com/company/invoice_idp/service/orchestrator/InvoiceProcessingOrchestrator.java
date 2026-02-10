package com.company.invoice_idp.service.orchestrator;

import org.springframework.stereotype.Service;

import com.company.invoice_idp.exception.BusinessValidationException;
import com.company.invoice_idp.model.FailureReason;
import com.company.invoice_idp.model.Invoice;
import com.company.invoice_idp.model.InvoiceStatus;
import com.company.invoice_idp.model.dto.ExtractionResult;
import com.company.invoice_idp.repository.InvoiceRepository;
import com.company.invoice_idp.service.InvoiceFailureService;
import com.company.invoice_idp.service.extraction.InvoiceExtractionService;
import com.company.invoice_idp.service.postprocessing.InvoicePostProcessor;
import com.company.invoice_idp.service.validation.InvoiceValidationService;

import com.company.invoice_idp.service.validation.BusinessInvoiceValidator;

import org.springframework.transaction.annotation.Transactional;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

import java.util.List;

@Service
public class InvoiceProcessingOrchestrator {
    private final InvoiceRepository invoiceRepository;
    private final InvoiceExtractionService extractionService;
    private final InvoicePostProcessor postProcessor;
    private final InvoiceValidationService validationService;
    private final List<BusinessInvoiceValidator> businessValidators;
    private final InvoiceFailureService failureService;
    private final MeterRegistry meterRegistry;



    public InvoiceProcessingOrchestrator(
            InvoiceRepository invoiceRepository,
            InvoiceExtractionService extractionService,
            InvoicePostProcessor postProcessor,
            InvoiceValidationService validationService,
            List<BusinessInvoiceValidator> businessValidators,
            InvoiceFailureService failureService, MeterRegistry meterRegistry){

        this.invoiceRepository = invoiceRepository;
        this.extractionService = extractionService;
        this.postProcessor = postProcessor;
        this.validationService = validationService;
        this.businessValidators = businessValidators;
        this.failureService = failureService;
        this.meterRegistry = meterRegistry;
    }
    @Transactional
    public void process(Long invoiceId){

        Timer.Sample sample = Timer.start(meterRegistry);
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

            // 4. Populate fields
            invoice.setInvoiceNumber(result.getInvoiceNumber());
            invoice.setVendorName(result.getVendorName());
            invoice.setTotalAmount(result.getTotalAmount());

            // 5. Post processing 
            postProcessor.postProcess(invoice);

            // 6. Buisiness Validation
            businessValidators.forEach(v->v.validate(invoice));
            
            // 7. Mark process success
            invoice.setStatus(InvoiceStatus.PROCESSED);
            invoiceRepository.save(invoice);

            sample.stop(
            Timer.builder("document.processing.duration")
                .tag("documentType", "INVOICE")
                .tag("outcome", "SUCCESS")
                .register(meterRegistry)
        );


        } catch (BusinessValidationException e) {
            // an error occured -> Failed
            failureService.markFailure(invoice, FailureReason.BUSINESS_VALIDATION_FAILED, e.getMessage());
            sample.stop(
            Timer.builder("document.processing.duration")
                .tag("documentType", "INVOICE")
                .tag("outcome", "FAILED")
                .register(meterRegistry)
        );
            throw e;
        } catch(Exception e){
            failureService.markFailure(invoice, FailureReason.INTERNAL_SERVER_ERROR,
                 "An internal error occurred during processing.");
            sample.stop(
            Timer.builder("document.processing.duration")
                .tag("documentType", "INVOICE")
                .tag("outcome", "FAILED")
                .register(meterRegistry)
        );
            throw e;
        }
    }
}
