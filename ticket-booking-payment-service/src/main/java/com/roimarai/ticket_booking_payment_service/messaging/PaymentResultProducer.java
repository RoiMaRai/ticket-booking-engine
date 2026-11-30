package com.roimarai.ticket_booking_payment_service.messaging;

import com.roimarai.ticket_booking_shared.messaging.PaymentResultEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentResultProducer {
    private final KafkaTemplate<String, PaymentResultEvent> kafkaTemplate;

    public PaymentResultProducer(KafkaTemplate<String, PaymentResultEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPaymentResult(PaymentResultEvent paymentResultEvent) {
        kafkaTemplate.send("ticket-purchase-result", paymentResultEvent.reservationId().toString(), paymentResultEvent);
    }
}
