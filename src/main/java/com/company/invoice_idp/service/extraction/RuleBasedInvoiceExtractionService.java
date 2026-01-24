package com.company.invoice_idp.service.extraction;

import org.springframework.stereotype.Service;
import com.company.invoice_idp.model.Invoice;

@Service
public class RuleBasedInvoiceExtractionService implements InvoiceExtractionService {

    @Override
    public void extract(Invoice invoice){
        invoice.setInvoiceNumber("INV-"+invoice.getId());
        invoice.setVendorName("Sample Vendor");
        invoice.setTotalAmount(1000.00);

    }

    
}

