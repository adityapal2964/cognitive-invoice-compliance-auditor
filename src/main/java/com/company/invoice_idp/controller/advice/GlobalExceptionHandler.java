package com.company.invoice_idp.controller.advice;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.company.invoice_idp.exception.BusinessValidationException;
import com.company.invoice_idp.exception.InvalidInvoiceStateException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(BusinessValidationException.class)
    public ResponseEntity<?> handleBusinessValidation(BusinessValidationException ex){
        return ResponseEntity.badRequest().body(
            Map.of(
                "timestamp", LocalDateTime.now(),
                "error", "BUSINESS_VALIDATION_FAILED",
                "message", ex.getMessage()

            )
        );
    }

    @ExceptionHandler(InvalidInvoiceStateException.class)
    public ResponseEntity<?> handleInvalidInvoiceState(InvalidInvoiceStateException ex){
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
            Map.of(
                "timestamp", LocalDateTime.now(),
                "error", "INVALID_INVOICE_STATE",
                "message", ex.getMessage()
            )
        );
    }
}
