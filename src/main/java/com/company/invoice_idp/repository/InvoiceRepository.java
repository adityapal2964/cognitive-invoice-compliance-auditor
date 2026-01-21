package com.company.invoice_idp.repository;

import com.company.invoice_idp.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
}


