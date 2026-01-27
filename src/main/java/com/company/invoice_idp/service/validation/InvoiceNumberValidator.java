package com.company.invoice_idp.service.validation;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.company.invoice_idp.exception.BusinessValidationException;
import com.company.invoice_idp.model.Invoice;

@Component
@Qualifier("businessValidation")
public class InvoiceNumberValidator implements BusinessInvoiceValidator{
    
    @Override
    public void validate(Invoice invoice){

        if(invoice.getInvoiceNumber() == null ||
             invoice.getInvoiceNumber().isBlank()){
                throw new BusinessValidationException("Invoice number is missing.");
            }
    }
}
