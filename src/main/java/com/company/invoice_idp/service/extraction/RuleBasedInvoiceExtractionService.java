package com.company.invoice_idp.service.extraction;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import com.company.invoice_idp.model.Invoice;
import com.company.invoice_idp.model.dto.ExtractionResult;

@Service
public class RuleBasedInvoiceExtractionService implements InvoiceExtractionService {

    @Override
    public ExtractionResult extract(String filePath){
        ExtractionResult result = new ExtractionResult();
        result.setInvoiceNumber("INV-001");
        result.setVendorName("Sample Vendor");
        result.setTotalAmount(new BigDecimal(1234.56));
        return result;

    }

    
}

