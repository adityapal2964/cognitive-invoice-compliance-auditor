package com.company.invoice_idp.controller;

import com.company.invoice_idp.service.InvoiceRetryService;
import com.company.invoice_idp.service.orchestrator.InvoiceProcessingOrchestrator;

import io.micrometer.core.instrument.MeterRegistry;

import com.company.invoice_idp.model.Invoice;
import com.company.invoice_idp.model.InvoiceStatus;
import com.company.invoice_idp.repository.InvoiceRepository;

import com.company.invoice_idp.model.DocumentType;
import com.company.invoice_idp.service.AsyncDocumentProcessingService;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.io.File;

import java.util.Map;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceProcessingOrchestrator orchestrator;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceRetryService invoiceRetryService;
    private final AsyncDocumentProcessingService asyncDocumentProcessingService;
    private final MeterRegistry meterRegistry;


    public InvoiceController (InvoiceRepository invoiceRepository,
            InvoiceProcessingOrchestrator orchestrator,
            InvoiceRetryService invoiceRetryService, AsyncDocumentProcessingService asyncDocumentProcessingService, MeterRegistry meterRegistry) {
        this.invoiceRepository = invoiceRepository;
        this.orchestrator = orchestrator;
        this.invoiceRetryService = invoiceRetryService;
        this.asyncDocumentProcessingService = asyncDocumentProcessingService;
        this.meterRegistry = meterRegistry;
    }

    @PostMapping("/{id}/process")
    public ResponseEntity<String> processInvoice(@PathVariable Long id) {
        meterRegistry.counter(
            "document.processing.invocations",
            "execution", "SYNC",
            "documentType", "INVOICE"
        ).increment();
        orchestrator.process(id);
        return ResponseEntity.ok("Invoice processing completed");
    }

    @PostMapping("/{id}/process-async")
    public ResponseEntity<String> processAsync(@PathVariable long id){
        meterRegistry.counter(
            "document.processing.invocations",
            "execution", "ASYNC",
            "documentType", "INVOICE"
        ).increment();
        asyncDocumentProcessingService.processAsync(id);
        return ResponseEntity.accepted().body("Document processing started asynchronously.");
    }

    @PostMapping("/{id}/retry")
    public ResponseEntity<?> retryInoice(@PathVariable Long id){
        Invoice invoice = invoiceRetryService.retry(id);
        return ResponseEntity.ok(
            Map.of(
                "message", "Invoice reset succesfully, ready for preprocessing.",
                "InvoiceId: ", invoice.getId(),
                "retryCount: ", invoice.getRetryCount()
            )
        );
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadInvoice(
        @RequestParam("file") MultipartFile file,
        @RequestParam("documentType") DocumentType documentType) {

    System.out.println(">>> uploadInvoice() endpoint HIT");

    // 1️⃣ Basic validations
    if (file.isEmpty()) {
        return ResponseEntity.badRequest().body("File is empty");
    }

    if (file.getOriginalFilename() == null ||
            !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
        return ResponseEntity.badRequest().body("Only PDF files are allowed");
    }



    try {
        // 2️⃣ Save file to disk
        String uploadDir = "/tmp/invoices"; // choose a proper path later
        new File(uploadDir).mkdirs();

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        File savedFile = new File(uploadDir, fileName);

        file.transferTo(savedFile);

        // 3️⃣ Create invoice metadata ONLY
        Invoice invoice = new Invoice();
        invoice.setStatus(InvoiceStatus.UPLOADED);
        invoice.setFilePath(savedFile.getAbsolutePath());

        invoice.setDocumentType(documentType);

        invoiceRepository.save(invoice);

        return ResponseEntity.ok(
                "Invoice uploaded successfully. ID = " + invoice.getId()
        );

    } catch (Exception e) {
        e.printStackTrace();
        return ResponseEntity.internalServerError()
                .body("Failed to upload invoice");
    }
}
    
}
