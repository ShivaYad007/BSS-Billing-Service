package com.nwf.billing.messaging;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.nwf.billing.common.constants.KafkaConstants;
import com.nwf.billing.dto.kafka.InvoiceGeneratedEvent;
import com.nwf.billing.entity.Invoice;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendInvoiceGeneratedEvent(Invoice invoice) {
        log.info("Sending invoice generated event for invoice: {}", invoice.getInvoiceNumber());

        InvoiceGeneratedEvent event = InvoiceGeneratedEvent.builder()
                .invoiceId(invoice.getId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .billingAccountId(invoice.getBillingAccountId())
                .totalAmount(invoice.getTotalAmount())
                .dueDate(invoice.getDueDate())
                .invoiceDate(invoice.getInvoiceDate())
                .build();

        try {
            kafkaTemplate.send(KafkaConstants.INVOICE_GENERATED_TOPIC, invoice.getInvoiceNumber(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Successfully sent event for invoice: {}", invoice.getInvoiceNumber());
                    } else {
                        log.error("Failed to send event for invoice: {}", invoice.getInvoiceNumber(), ex);
                    }
                });
        } catch (Exception e) {
            log.error("Error dispatching Kafka event for invoice {}: {}", invoice.getInvoiceNumber(), e.getMessage());
        }
    }
}
