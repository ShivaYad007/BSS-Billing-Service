package com.nwf.billing.messaging;

import java.util.UUID;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nwf.billing.common.constants.KafkaConstants;
import com.nwf.billing.dto.kafka.PaymentEvent;
import com.nwf.billing.entity.PaymentSnapshot;
import com.nwf.billing.repository.PaymentSnapshotRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentConsumer {

    private final PaymentSnapshotRepository paymentSnapshotRepository;

    @KafkaListener(
        topics = KafkaConstants.PAYMENT_TOPIC,
        groupId = KafkaConstants.BILLING_GROUP_ID,
        containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void consumePaymentEvent(PaymentEvent event) {
        log.info("Received payment event for invoice: {}", event.getInvoiceId());
        
        try {
            java.util.List<PaymentSnapshot> snapshots = paymentSnapshotRepository.findByInvoiceId(event.getInvoiceId());
            PaymentSnapshot snapshot;
            
            if (snapshots.isEmpty()) {
                snapshot = PaymentSnapshot.builder()
                        .id(UUID.randomUUID())
                        .invoiceId(event.getInvoiceId())
                        .build();
            } else {
                snapshot = snapshots.get(0);
            }

            snapshot.setPaymentStatus(event.getPaymentStatus());
            snapshot.setPaidAmount(event.getPaidAmount());
            snapshot.setLastUpdated(event.getPaymentTimestamp());

            paymentSnapshotRepository.save(snapshot);
            log.info("Successfully updated payment snapshot for invoice: {}", event.getInvoiceId());
            
        } catch (Exception e) {
            log.error("Error processing payment event for invoice {}: {}", event.getInvoiceId(), e.getMessage());
            // In a real industry standard app, you might send to a Dead Letter Topic (DLT)
        }
    }
}
