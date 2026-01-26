package com.company.invoice_idp.service.validation;

import com.company.invoice_idp.model.Invoice;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class InvoiceValidationService {
    private final List<InvoiceValidator> preValidators;
    
    public InvoiceValidationService(@Qualifier("preValidation") List<InvoiceValidator> preValidatators){
        this.preValidators = preValidatators;
    }

    public void validate(Invoice invoice){
        for(InvoiceValidator validator: preValidators){
            validator.validate(invoice);
        }
    }
}
