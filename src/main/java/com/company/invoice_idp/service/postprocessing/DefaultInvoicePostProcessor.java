package com.company.invoice_idp.service.postprocessing;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.company.invoice_idp.model.Invoice;

@Service
public class DefaultInvoicePostProcessor implements InvoicePostProcessor{

    @Override
    public void postProcess(Invoice invoice){
        normalizeVendorName(invoice);
        normaliseTotalAmount(invoice);
    }

    private void normalizeVendorName(Invoice invoice){
        if(invoice.getVendorName()!=null){
            invoice.setVendorName(invoice.getVendorName().trim());
        }
    }

    private void normaliseTotalAmount(Invoice invoice){
        BigDecimal amount = invoice.getTotalAmount();
        if(amount!=null){
            invoice.setTotalAmount(amount.abs());
        }
    }
}
