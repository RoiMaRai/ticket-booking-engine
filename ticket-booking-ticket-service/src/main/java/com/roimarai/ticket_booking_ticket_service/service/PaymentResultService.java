package com.roimarai.ticket_booking_ticket_service.service;

import com.roimarai.ticket_booking_shared.messaging.PaymentResultEvent;
import com.roimarai.ticket_booking_ticket_service.model.Reservation;
import com.roimarai.ticket_booking_ticket_service.repository.ReservationRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PaymentResultService {
    private static final Logger log = LoggerFactory.getLogger(PaymentResultService.class);
    private final ReservationRepository reservationRepository;
    public PaymentResultService(ReservationRepository reservationRepository){
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public void applyPaymentResult(PaymentResultEvent event) {
        Optional<Reservation> found_reservation = reservationRepository.findById(event.reservationId());
        if (found_reservation.isEmpty()) {
            log.warn("No reservation {} for payment result, dropping", event.reservationId());
            return;
        }
        Reservation reservation = found_reservation.get();
    }
}
