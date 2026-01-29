package com.company.invoice_idp.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "invoice")
@Data
public class Invoice {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType documentType;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 100)
    private String vendorName;
    @Column(length = 50)
    private String invoiceNumber;

    @Column(precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private InvoiceStatus status;

    @Column(nullable = false)
    private String filePath;

    @Column(name = "failure_reason", length =500)
    private String failureReason;

    @Column(name = "failed_at")
    private LocalDateTime failedAt;

    @Column(name = "retry_count")
    private int retryCount;
}

