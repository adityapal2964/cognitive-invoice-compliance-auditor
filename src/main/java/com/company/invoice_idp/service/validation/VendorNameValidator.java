package com.company.invoice_idp.service.validation;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.company.invoice_idp.exception.BusinessValidationException;
import com.company.invoice_idp.model.Invoice;

@Component
@Qualifier("businessValidation")
public class VendorNameValidator implements BusinessInvoiceValidator{
    
    @Override
    public void validate(Invoice invoice){
        if(invoice.getVendorName() == null ||
            invoice.getVendorName().isBlank()){
                throw new BusinessValidationException("Vendor name is missing.");
            }
    }
}
