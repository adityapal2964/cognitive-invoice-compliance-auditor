package com.company.invoice_idp.service.validation;

import com.company.invoice_idp.model.Invoice;

public interface InvoiceValidator {

    /**
     * Validates an invoice before processing.
     * Throws exception if validation fails.
     */
    void validate(Invoice invoice);
}
