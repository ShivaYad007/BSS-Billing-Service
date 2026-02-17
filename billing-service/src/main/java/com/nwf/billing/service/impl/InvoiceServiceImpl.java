package com.nwf.billing.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.nwf.billing.dto.InvoiceResponse;
import com.nwf.billing.entity.BillingAccount;
import com.nwf.billing.entity.BillingCycle;
import com.nwf.billing.entity.Invoice;
import com.nwf.billing.entity.InvoiceLineItem;
import com.nwf.billing.enums.InvoiceStatus;
import com.nwf.billing.repository.InvoiceLineItemRepository;
import com.nwf.billing.repository.InvoiceRepository;
import com.nwf.billing.repository.TaxDetailRepository;
import com.nwf.billing.service.AdjustmentService;
import com.nwf.billing.service.ChargeCalculationService;
import com.nwf.billing.service.InvoiceLineItemService;
import com.nwf.billing.service.InvoiceService;
import com.nwf.billing.service.TaxCalculationService;
import com.nwf.billing.service.TaxDetailsServcie;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ChargeCalculationService chargeCalculationService;
    private final TaxCalculationService taxCalculationService;
    private final AdjustmentService adjustmentService;
    private final InvoiceLineItemRepository lineItemRepository;
    private final InvoiceLineItemService lineItemService;
    private final TaxDetailsServcie taxDetailsServcie;
    private final TaxDetailRepository taxDetailRepository;

    // ===================== WRITE =====================

    @Transactional
    @Override
    public void generateInvoice(BillingAccount account, BillingCycle billingCycle, LocalDate billingDate) {

        List<InvoiceLineItem> charges =
                chargeCalculationService.calculateCharges(account, billingCycle);

        BigDecimal subtotal = sum(charges);

        BigDecimal adjustments =
                adjustmentService.calculateAdjustments(account, billingCycle);

        BigDecimal tax =
                taxCalculationService.calculateTax(subtotal, account.getTaxRegion());

        BigDecimal total = subtotal.add(tax).add(adjustments);

        Invoice invoice = Invoice.builder()
                .id(UUID.randomUUID())
                .invoiceNumber(generateInvoiceNumber())
                .billingAccountId(account.getId())
                .billingCycleId(billingCycle.getId())
                .invoiceDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(15))
                .subtotal(subtotal)
                .taxAmount(tax)
                .totalAmount(total)
                .amountDue(total)
                .status(InvoiceStatus.GENERATED)
                .build();

        invoiceRepository.save(invoice);

        charges.forEach(item -> {
            item.setId(UUID.randomUUID());
            item.setInvoiceId(invoice.getId());
            lineItemRepository.save(item);
        });
        

        taxDetailRepository.save(
                taxCalculationService.buildTaxDetail(invoice, tax)
        );
    }

    // ===================== READ =====================

    @Override
    public InvoiceResponse getInvoiceById(UUID invoiceId) {

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        return mapToResponse(invoice);
    }

    @Override
    public List<InvoiceResponse> getInvoiceByBillingAccountId(UUID billingAccountId) {

        return invoiceRepository.findByBillingAccountId(billingAccountId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    
    @Override
    public List<InvoiceResponse> getInvoicesByBillingCycleId(UUID billingCycleId) {

        return invoiceRepository.findByBillingCycleId(billingCycleId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<InvoiceResponse> getAllInvoices() {

        return invoiceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ===================== HELPERS =====================

    private String generateInvoiceNumber() {
        return "INV-" +
                YearMonth.now().format(DateTimeFormatter.ofPattern("yyyyMM")) +
                "-" +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private BigDecimal sum(List<InvoiceLineItem> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return items.stream()
                .map(InvoiceLineItem::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    

    private InvoiceResponse mapToResponse(Invoice invoice) {

        return InvoiceResponse.builder()
                .invoiceId(invoice.getId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .billingAccountId(invoice.getBillingAccountId())
                .invoiceDate(invoice.getInvoiceDate())
                .dueDate(invoice.getDueDate())
                .subtotal(invoice.getSubtotal())
                .taxAmount(invoice.getTaxAmount())
                .totalAmount(invoice.getTotalAmount())
                .amountDue(invoice.getAmountDue())
                .status(invoice.getStatus().name())
                .lineItems(lineItemService.getLineItemByInvoiceId(invoice.getId()))
                .taxes(taxDetailsServcie.getTaxdetailsByInvoiceId(invoice.getId()))
                .build();
    }
}