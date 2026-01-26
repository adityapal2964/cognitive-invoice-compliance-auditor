package com.company.invoice_idp.service.postprocessing;

import com.company.invoice_idp.model.Invoice;

public interface InvoicePostProcessor {
    void postProcess(Invoice invoice);
}
