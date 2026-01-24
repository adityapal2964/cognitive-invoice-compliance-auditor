package com.company.invoice_idp.controller;

import com.company.invoice_idp.service.orchestrator.InvoiceProcessingOrchestrator;
import com.company.invoice_idp.ocr.OcrTextExtractor;
import com.company.invoice_idp.util.PdfTextExtractor;
import com.company.invoice_idp.model.Invoice;
import com.company.invoice_idp.model.InvoiceStatus;
import com.company.invoice_idp.repository.InvoiceRepository;
import com.company.invoice_idp.service.orchestrator.InvoiceProcessingOrchestrator;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceProcessingOrchestrator orchestrator;
    private final InvoiceRepository invoiceRepository;


    public InvoiceController (InvoiceRepository invoiceRepository, InvoiceProcessingOrchestrator orchestrator) {
        this.invoiceRepository = invoiceRepository;
        this.orchestrator = orchestrator;
    }

    @PostMapping("/{id}/process")
    public ResponseEntity<String> processInvoice(@PathVariable Long id) {
        orchestrator.process(id);
        return ResponseEntity.ok("Invoice processing completed");
    }


    @PostMapping("/upload")
    public ResponseEntity<String> uploadInvoice(
            @RequestParam("file") MultipartFile file) {

        System.out.println(">>> uploadInvoice() endpoint HIT");

        // 1️⃣ Validations
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("File is empty");
        }

        if (file.getOriginalFilename() == null ||
                !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
            return ResponseEntity.badRequest().body("Only PDF files are allowed");
        }

        // 2️⃣ Extract raw text from PDF
String extractedText;

try {
    // First try normal PDF text extraction
    extractedText = PdfTextExtractor.extractText(file.getInputStream());

    if (extractedText == null || extractedText.trim().length() < 10) {
        System.out.println(">>> PDF text empty or too small. Running OCR...");
        extractedText = OcrTextExtractor.extractText(file.getInputStream());
    }

} catch (Exception e) {
    e.printStackTrace();
    return ResponseEntity.internalServerError()
            .body("Failed to read PDF content");
}


        // 🔍 Log extracted text
        System.out.println("========== EXTRACTED PDF TEXT ==========");
        System.out.println("Text Length: " + extractedText.length());
        System.out.println(extractedText);
        System.out.println("========================================");

        // 4️⃣ Save invoice
        Invoice invoice = new Invoice();
        invoice.setVendorName("UNKNOWN");
        invoice.setInvoiceNumber("PENDING");
        invoice.setTotalAmount(0.0);
        invoice.setStatus(InvoiceStatus.UPLOADED);

        invoiceRepository.save(invoice);

        return ResponseEntity.ok(
                "Invoice uploaded & text extracted. ID = " + invoice.getId()
        );
    }
}
