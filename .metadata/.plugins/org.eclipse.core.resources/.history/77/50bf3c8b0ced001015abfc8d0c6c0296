package com.nwf.billing.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillingRunRequest {

	@NotNull
    private LocalDate billingPeriodStart;

	@NotNull
    private LocalDate billingPeriodEnd;

	@NotBlank
    private String triggeredBy; // SYSTEM / ADMIN
    
}
