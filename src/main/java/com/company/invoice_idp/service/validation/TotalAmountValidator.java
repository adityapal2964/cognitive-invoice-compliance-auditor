package com.company.invoice_idp.service.validation;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.company.invoice_idp.exception.BusinessValidationException;
import com.company.invoice_idp.model.Invoice;

@Component
@Qualifier("businessValidation")
public class TotalAmountValidator  implements BusinessInvoiceValidator{

    @Override
    public void validate(Invoice invoice){
        if(invoice.getTotalAmount() == null || 
            invoice.getTotalAmount().compareTo(BigDecimal.ZERO)<=0){
                throw new BusinessValidationException("Total amount should be greater than zero.");
            }
    }
}
