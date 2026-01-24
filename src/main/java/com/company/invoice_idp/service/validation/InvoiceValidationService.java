package com.company.invoice_idp.service.validation;

import com.company.invoice_idp.model.Invoice;
import org.springframework.stereotype.Service;

import java.util.List;

import javax.xml.validation.Validator;

@Service
public class InvoiceValidationService {
    private final List<InvoiceValidator> validators;
    
    public InvoiceValidationService(List<InvoiceValidator> validatators){
        this.validators = validatators;
    }

    public void validate(Invoice invoice){
        for(InvoiceValidator validator: validators){
            validator.validate(invoice);
        }
    }
}
