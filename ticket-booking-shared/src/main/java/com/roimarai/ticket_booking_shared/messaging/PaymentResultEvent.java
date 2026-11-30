package com.roimarai.ticket_booking_shared.messaging;

public record PaymentResultEvent(
        Long reservationId,
        PaymentStatus status
) {
}
