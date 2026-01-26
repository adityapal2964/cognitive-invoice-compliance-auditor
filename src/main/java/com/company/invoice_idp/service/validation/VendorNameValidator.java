package com.company.invoice_idp.service.validation;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.company.invoice_idp.exception.InvoiceValidationException;
import com.company.invoice_idp.model.Invoice;

@Component
@Qualifier("businessValidation")
public class VendorNameValidator implements BusinessInvoiceValidator{
    
    @Override
    public void validate(Invoice invoice){
        if(invoice.getVendorName() == null ||
            invoice.getVendorName().isBlank()){
                throw new InvoiceValidationException("Vendor name is missing.");
            }
    }
}
