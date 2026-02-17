  package com.nwf.billing;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/health")
@RequiredArgsConstructor
@Validated
public class HealthController {

	@GetMapping
	public String health() {
		return "billing service is UP";
	}
}
