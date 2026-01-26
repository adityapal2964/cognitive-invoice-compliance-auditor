package com.company.invoice_idp.service.extraction;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import com.company.invoice_idp.model.Invoice;
import com.company.invoice_idp.model.dto.ExtractionResult;

import org.apache.pdfbox.Loader;

@Service
public class RuleBasedInvoiceExtractionService implements InvoiceExtractionService {

    @Override
    public ExtractionResult extract(String filePath){
        String text = extractTextFromPdf(filePath);
        ExtractionResult result = new ExtractionResult();

        String invoiceNumber = extractInvoiceNumber(text);
        result.setInvoiceNumber(invoiceNumber);
        System.out.println("Extracted Invoice Number : "+invoiceNumber);

        String vendorName = extractVendorName(text);
        result.setVendorName(vendorName);
        System.out.println("Extracted Vendor Name: "+vendorName);

        BigDecimal amount = extractTotalAmount(text);
        result.setTotalAmount(amount);
        System.out.println("Extracted Amount: "+amount);


        return result;
    }
    private String extractTextFromPdf(String filePath){
        try(PDDocument document = Loader.loadPDF(new File(filePath))){
            PDFTextStripper textStripper = new PDFTextStripper();
            return textStripper.getText(document);
        }catch(IOException e){
            throw new RuntimeException("Failed to read PDF file.",e);
        }
    }

    private String extractInvoiceNumber(String text){
        if(text == null){
            return null;
        }
        Pattern pattern = Pattern.compile("(?i)invoice\\s*(no|number)?\\s*[:#]?\\s*([A-Z0-9-]+)");

        Matcher matcher = pattern.matcher(text);

        if(matcher.find()){
            return matcher.group(2);
        }
        return null;
    }

    private String extractVendorName(String text){
        if(text == null)return null;
        String[] lines = text.split("\\R");

        for(String line : lines){
            String lower = line.toLowerCase();

            if(lower.startsWith("vendor")){
                String[] parts = line.split(":",2);
                if(parts.length ==2){
                    return parts[1];
                }
            }
        }
        return null;
    }
    private BigDecimal extractTotalAmount(String text){
        if(text == null)return null;

        Pattern pattern = Pattern.compile(
            "(?i)(total amount|grand total|amount due|total)\\s*[:]?\\s*([0-9,]+(\\.\\d{2})?)");
        Matcher matcher = pattern.matcher(text);

        if(matcher.find()){
            String rawAmount = matcher.group(2).replace(",","");
            return new BigDecimal(rawAmount);
        }
        return null;
    }
    
}

