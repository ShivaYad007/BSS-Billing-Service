package com.nwf.billing.controller;

import java.time.LocalDate;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nwf.billing.dto.BillingRunResponse;
import com.nwf.billing.dto.CustomApiResponse;
import com.nwf.billing.service.BillingRunService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/billing-runs")
@RequiredArgsConstructor
@Slf4j
public class BillingRunController {

	@Autowired
    private final BillingRunService billingRunService;

    /**
     * Manual trigger for daily billing run.
     * If billingDate is not provided, today's date will be used.
     */
    @PostMapping("/execute")
    public ResponseEntity<CustomApiResponse<BillingRunResponse>> startBillingRun(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate billingDate
    ) {

        // Generate request-level identifier
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);

        try {
            log.info("Manual billing run API triggered");

            LocalDate runDate = billingDate != null ? billingDate : LocalDate.now();
            log.info("Resolved billing run date: {}", runDate);

            log.info("Delegating billing run execution to service layer");
            BillingRunResponse response =
                    billingRunService.startBillingRun(runDate);

            log.info("Billing run executed successfully via API");

            return ResponseEntity.ok(
                    CustomApiResponse.success(
                            "Billing run executed successfully",
                            response
                    )
            );

        } finally {
            // Always clean MDC to avoid memory leaks
            MDC.clear();
        }
    }
}
