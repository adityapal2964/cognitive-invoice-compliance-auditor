package com.company.invoice_idp.service.extraction;

import com.company.invoice_idp.model.Invoice;
import com.company.invoice_idp.model.dto.ExtractionResult;

public interface InvoiceExtractionService {
    

    ExtractionResult extract(String filePath);
}
