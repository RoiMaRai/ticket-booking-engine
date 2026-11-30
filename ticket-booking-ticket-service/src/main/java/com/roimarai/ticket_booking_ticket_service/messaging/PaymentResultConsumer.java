package com.roimarai.ticket_booking_ticket_service.messaging;

import com.roimarai.ticket_booking_shared.messaging.PaymentResultEvent;
import com.roimarai.ticket_booking_ticket_service.service.PaymentResultService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentResultConsumer {
    private final PaymentResultService paymentResultService;
    public PaymentResultConsumer(PaymentResultService paymentResultService){
        this.paymentResultService = paymentResultService;
    }

    @KafkaListener(topics = "ticket-purchase-result", groupId = "booking-result-group")
    public void consumePaymentResult(PaymentResultEvent event){
        paymentResultService.applyPaymentResult(event);
    }
}
