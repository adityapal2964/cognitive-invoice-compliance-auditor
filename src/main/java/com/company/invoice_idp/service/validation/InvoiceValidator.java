package com.company.invoice_idp.service.validation;

import com.company.invoice_idp.model.Invoice;

public interface InvoiceValidator {
    
    void validate(Invoice invoice);
}
