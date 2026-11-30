package com.roimarai.ticket_booking_payment_service.messaging;

import com.roimarai.ticket_booking_shared.messaging.PaymentResultEvent;
import com.roimarai.ticket_booking_shared.messaging.PaymentStatus;
import com.roimarai.ticket_booking_shared.messaging.PurchaseRequestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class PaymentEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);
    private final PaymentResultProducer paymentResultProducer;
    public PaymentEventConsumer(PaymentResultProducer paymentResultProducer) {
        this.paymentResultProducer = paymentResultProducer;
    }

    private PaymentStatus simulatePayment(double successChance) {
        return ThreadLocalRandom.current().nextDouble() < successChance ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;
    }

    @KafkaListener(topics = "ticket-purchase-requested", groupId = "payment-group")
    public void consumePurchaseRequested(PurchaseRequestedEvent event){
        PaymentStatus status = simulatePayment(0.8);
        PaymentResultEvent paymentResultEvent = new PaymentResultEvent(event.reservationId(), status);
        paymentResultProducer.publishPaymentResult(paymentResultEvent);
        log.info("Sent PaymentResultEvent for {} with status [{}]", event.reservationId(), status);
    }
}