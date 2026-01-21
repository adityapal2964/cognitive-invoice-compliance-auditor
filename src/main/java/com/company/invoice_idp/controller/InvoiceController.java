package com.company.invoice_idp.controller;

import com.company.invoice_idp.model.Invoice;
import com.company.invoice_idp.model.InvoiceStatus;
import com.company.invoice_idp.repository.InvoiceRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceRepository invoiceRepository;

    // Constructor injection (best practice)
    public InvoiceController(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadInvoice(
            @RequestParam("file") MultipartFile file) {

        // 1️⃣ Validate file presence
        if (file.isEmpty()) {
            return ResponseEntity
                    .badRequest()
                    .body("File is empty");
        }

        // 2️⃣ Validate file type
        if (file.getOriginalFilename() == null ||
            !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
            return ResponseEntity
                    .badRequest()
                    .body("Only PDF files are allowed");
        }

        // 3️⃣ Create invoice metadata
        Invoice invoice = new Invoice();
        invoice.setVendorName("UNKNOWN");     // extracted later
        invoice.setInvoiceNumber("PENDING");  // extracted later
        invoice.setTotalAmount(0.0);          // extracted later
        invoice.setStatus(InvoiceStatus.UPLOADED);

        // 4️⃣ Save to database
        invoiceRepository.save(invoice);

        return ResponseEntity.ok(
                "Invoice uploaded successfully. ID = " + invoice.getId()
        );
    }
}

