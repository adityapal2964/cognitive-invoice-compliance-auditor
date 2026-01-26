package com.company.invoice_idp.service.validation;

import com.company.invoice_idp.exception.InvoiceValidationException;
import com.company.invoice_idp.model.Invoice;
import com.company.invoice_idp.model.InvoiceStatus;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@Qualifier("preValidation")
public class InvoiceStatusValidator implements InvoiceValidator {

    @Override
    public void validate(Invoice invoice) {

        if (invoice.getStatus() != InvoiceStatus.UPLOADED) {
            throw new InvoiceValidationException(
                "Invoice cannot be processed in state: " + invoice.getStatus()
            );
        }
    }
}
