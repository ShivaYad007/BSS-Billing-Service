package com.nwf.billing.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nwf.billing.common.constants.BillingConstants;
import com.nwf.billing.dto.InvoiceResponse;
import com.nwf.billing.entity.BillingAccount;
import com.nwf.billing.entity.BillingCycle;
import com.nwf.billing.entity.Invoice;
import com.nwf.billing.entity.InvoiceLineItem;
import com.nwf.billing.entity.PaymentSnapshot;
import com.nwf.billing.enums.ChargeType;
import com.nwf.billing.enums.InvoiceStatus;
import com.nwf.billing.messaging.NotificationProducer;
import com.nwf.billing.repository.InvoiceLineItemRepository;
import com.nwf.billing.repository.InvoiceRepository;
import com.nwf.billing.repository.PaymentSnapshotRepository;
import com.nwf.billing.repository.TaxDetailRepository;
import com.nwf.billing.service.AdjustmentService;
import com.nwf.billing.service.ChargeCalculationService;
import com.nwf.billing.service.InvoiceLineItemService;
import com.nwf.billing.service.InvoiceService;
import com.nwf.billing.service.TaxCalculationService;
import com.nwf.billing.service.TaxDetailsService;

import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;

/**
 * Core implementation of {@link InvoiceService} responsible for the end-to-end 
 * invoice lifecycle, including generation, calculation orchestration, and retrieval.
 */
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
    private final TaxDetailsService taxDetailsService;
    private final TaxDetailRepository taxDetailRepository;
    private final PaymentSnapshotRepository paymentSnapshotRepository;
    private final NotificationProducer notificationProducer;

    private static final DateTimeFormatter INV_NUM_FORMATTER = DateTimeFormatter.ofPattern("yyyyMM");

    // --- Write Operations ---

    /**
     * Generates a new invoice for a billing account by aggregating current charges,
     * past dues (with late fees), adjustments, and taxes.
     */
    @Transactional
    @Override
    public void generateInvoice(BillingAccount account, BillingCycle billingCycle, LocalDate billingDate) {
        log.info("Generating invoice for account {} for cycle {}", account.getAccountId(), billingCycle.getCycleMonth());

        // 1. Core Charge Calculation
        List<InvoiceLineItem> charges = chargeCalculationService.calculateCharges(account, billingCycle);

        // 2. Past Due & Late Fee Assessment
        PreviousBalanceResult prevResult = evaluatePreviousBalance(account.getId(), billingDate);
        if (prevResult.getLateFee().compareTo(BigDecimal.ZERO) > 0) {
            charges.add(createLateFeeLineItem(billingDate, prevResult.getLateFee()));
        }

        // 3. Tax & Adjustment Aggregation
        BigDecimal subtotal = calculateSum(charges);
        BigDecimal adjustments = adjustmentService.calculateAdjustments(account, billingCycle);
        BigDecimal taxAmount = taxCalculationService.calculateTax(subtotal, account.getTaxRegion());

        // 4. Persistence
        BigDecimal totalAmount = subtotal.add(taxAmount).add(adjustments).add(prevResult.getOutstandingBalance());
        Invoice invoice = persistInvoice(account, billingCycle, prevResult.getOutstandingBalance(), subtotal, taxAmount, totalAmount);

        saveLineItems(charges, invoice.getId());
        saveTaxDetails(invoice, taxAmount);

        log.info("Successfully generated invoice {} for amount {}", invoice.getInvoiceNumber(), totalAmount);

        // 5. Notify External Services (e.g., Notification Service) via Kafka
        notificationProducer.sendInvoiceGeneratedEvent(invoice);
    }

    // --- Read Operations ---

    @Override
    public InvoiceResponse getInvoiceById(UUID invoiceId) {
        return invoiceRepository.findById(invoiceId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Invoice not found with ID: " + invoiceId));
    }

    @Override
    public List<InvoiceResponse> getInvoiceByBillingAccountId(UUID billingAccountId) {
        return invoiceRepository.findByBillingAccountId(billingAccountId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<InvoiceResponse> getInvoicesByBillingCycleId(UUID billingCycleId) {
        return invoiceRepository.findByBillingCycleId(billingCycleId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<InvoiceResponse> getAllInvoices() {
        return invoiceRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    // --- Internal Helpers ---

    private Invoice persistInvoice(BillingAccount account, BillingCycle cycle, BigDecimal prevBal, BigDecimal sub, BigDecimal tax, BigDecimal total) {
        Invoice invoice = Invoice.builder()
                .id(UUID.randomUUID())
                .invoiceNumber(generateInvoiceNumber())
                .billingAccountId(account.getId())
                .billingCycleId(cycle.getId())
                .invoiceDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(BillingConstants.INVOICE_DUE_DAYS))
                .previousBalance(prevBal)
                .subtotal(sub)
                .taxAmount(tax)
                .totalAmount(total)
                .amountDue(total)
                .status(InvoiceStatus.GENERATED)
                .build();
        return invoiceRepository.save(invoice);
    }

    private void saveLineItems(List<InvoiceLineItem> items, UUID invoiceId) {
        items.forEach(item -> {
            item.setId(UUID.randomUUID());
            item.setInvoiceId(invoiceId);
            lineItemRepository.save(item);
        });
    }

    private void saveTaxDetails(Invoice invoice, BigDecimal taxAmount) {
        taxDetailRepository.save(taxCalculationService.buildTaxDetail(invoice, taxAmount));
    }

    private PreviousBalanceResult evaluatePreviousBalance(UUID accountId, LocalDate runDate) {
        return invoiceRepository.findFirstByBillingAccountIdOrderByInvoiceDateDesc(accountId)
                .map(prevInvoice -> {
                    BigDecimal paid = paymentSnapshotRepository.findByInvoiceId(prevInvoice.getId()).stream()
                            .map(PaymentSnapshot::getPaidAmount)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    
                    BigDecimal outstanding = prevInvoice.getTotalAmount().subtract(paid);
                    BigDecimal lateFee = BigDecimal.ZERO;

                    if (outstanding.compareTo(BigDecimal.ZERO) > 0) {
                        LocalDate graceDeadline = prevInvoice.getDueDate().plusDays(BillingConstants.LATE_FEE_GRACE_PERIOD_DAYS);
                        if (runDate.isAfter(graceDeadline)) {
                            lateFee = BillingConstants.LATE_FEE_AMOUNT;
                        }
                    }
                    return new PreviousBalanceResult(outstanding.max(BigDecimal.ZERO), lateFee);
                })
                .orElse(new PreviousBalanceResult(BigDecimal.ZERO, BigDecimal.ZERO));
    }

    private InvoiceLineItem createLateFeeLineItem(LocalDate date, BigDecimal fee) {
        return InvoiceLineItem.builder()
                .description("Late Payment Fee")
                .chargeType(ChargeType.LATE_FEE)
                .startDate(date)
                .endDate(date)
                .quantity(1)
                .unitPrice(fee)
                .amount(fee)
                .build();
    }

    private String generateInvoiceNumber() {
        return BillingConstants.INVOICE_PREFIX +
                YearMonth.now().format(INV_NUM_FORMATTER) + "-" +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private BigDecimal calculateSum(List<InvoiceLineItem> items) {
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
                .previousBalance(invoice.getPreviousBalance())
                .subtotal(invoice.getSubtotal())
                .taxAmount(invoice.getTaxAmount())
                .totalAmount(invoice.getTotalAmount())
                .amountDue(invoice.getAmountDue())
                .status(invoice.getStatus().name())
                .lineItems(lineItemService.getLineItemByInvoiceId(invoice.getId()))
                .taxes(taxDetailsService.getTaxdetailsByInvoiceId(invoice.getId()))
                .build();
    }

    @Value
    private static class PreviousBalanceResult {
        BigDecimal outstandingBalance;
        BigDecimal lateFee;
    }
}
