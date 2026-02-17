package com.nwf.billing.controller;

import java.util.List;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nwf.billing.dto.CustomApiResponse;
import com.nwf.billing.dto.InvoiceResponse;
import com.nwf.billing.service.InvoiceService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
@Slf4j
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping("/{invoiceId}")
    public ResponseEntity<CustomApiResponse<InvoiceResponse>> getInvoice(
            @PathVariable UUID invoiceId) {

        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        MDC.put("invoiceId", invoiceId.toString());

        try {
            log.info("Get invoice API triggered");

            InvoiceResponse response = invoiceService.getInvoiceById(invoiceId);

            log.info("Invoice fetched successfully");

            return ResponseEntity.ok(
                    CustomApiResponse.success("Invoice fetched successfully", response)
            );
        } finally {
            MDC.clear();
        }
    }

    @GetMapping("/billing-account/{billingAccountId}")
    public ResponseEntity<CustomApiResponse<List<InvoiceResponse>>> getInvoiceByBillingAccountId(
            @PathVariable UUID billingAccountId) {

        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        MDC.put("billingAccountId", billingAccountId.toString());

        try {
            log.info("Get invoices by billing account API triggered");

            List<InvoiceResponse> invoices =
                    invoiceService.getInvoiceByBillingAccountId(billingAccountId);

            log.info("Invoices fetched successfully for billing account. count={}", invoices.size());

            return ResponseEntity.ok(
                    CustomApiResponse.success("Customer invoices fetched successfully", invoices)
            );
        } finally {
            MDC.clear();
        }
    }

    @GetMapping("/billing-cycle/{billingCycleId}")
    public ResponseEntity<CustomApiResponse<List<InvoiceResponse>>> getInvoicesByBillingCycleId(
            @PathVariable UUID billingCycleId) {

        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        MDC.put("billingCycleId", billingCycleId.toString());

        try {
            log.info("Get invoices by billing cycle API triggered");

            List<InvoiceResponse> invoices =
                    invoiceService.getInvoicesByBillingCycleId(billingCycleId);

            log.info("Invoices fetched successfully for billing cycle. count={}", invoices.size());

            return ResponseEntity.ok(
                    CustomApiResponse.success("Invoices by billing cycle fetched successfully", invoices)
            );
        } finally {
            MDC.clear();
        }
    }

    @GetMapping
    public ResponseEntity<CustomApiResponse<List<InvoiceResponse>>> getAllInvoices() {

        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);

        try {
            log.info("Get all invoices API triggered");

            List<InvoiceResponse> invoices = invoiceService.getAllInvoices();

            log.info("All invoices fetched successfully. count={}", invoices.size());

            return ResponseEntity.ok(
                    CustomApiResponse.success("Invoices fetched successfully", invoices)
            );
        } finally {
            MDC.clear();
        }
    }
}
