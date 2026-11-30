package com.roimarai.ticket_booking_ticket_service.service;

import com.roimarai.ticket_booking_shared.messaging.PaymentResultEvent;
import com.roimarai.ticket_booking_shared.messaging.PaymentStatus;
import com.roimarai.ticket_booking_ticket_service.model.Event;
import com.roimarai.ticket_booking_ticket_service.model.Reservation;
import com.roimarai.ticket_booking_ticket_service.repository.EventRepository;
import com.roimarai.ticket_booking_ticket_service.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class PaymentResultService {
    private static final Logger log = LoggerFactory.getLogger(PaymentResultService.class);
    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    public PaymentResultService(EventRepository eventRepository, ReservationRepository reservationRepository, RedisTemplate<String, Object> redisTemplate){
        this.eventRepository = eventRepository;
        this.reservationRepository = reservationRepository;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public void applyPaymentResult(PaymentResultEvent event) {
        Optional<Reservation> foundReservation = reservationRepository.findById(event.reservationId());
        if (foundReservation.isEmpty()) {
            log.warn("No reservation {} for payment result, dropping", event.reservationId());
            return;
        }
        Reservation reservation = foundReservation.get();
        if (!"RESERVED".equals(reservation.getStatus())) {
            log.info("Reservation {} already {}, skipping duplicate payment result", reservation.getId(), reservation.getStatus());
            return;
        }
        if (PaymentStatus.SUCCESS.equals(event.status())) {
            reservation.setStatus("PAID");
            reservationRepository.save(reservation);
        } else if (PaymentStatus.FAILED.equals(event.status())) {
            reservation.setStatus("CANCELLED");
            reservationRepository.save(reservation);

            Optional<Event> foundEvent = eventRepository.findWithLockById(reservation.getEventId());
            if (foundEvent.isEmpty()) {
                log.warn("Event {} for reservation {} is missing — data corruption, skipping",
                        reservation.getEventId(), reservation.getId());
                return;
            }

            Event currentEvent = foundEvent.get();
            currentEvent.setAvailableSeats(currentEvent.getAvailableSeats() + reservation.getSeatCount());
            eventRepository.save(currentEvent);

            String eventKey = "event:" + reservation.getEventId();
            redisTemplate.delete(eventKey);
        } else {
            log.warn("Reservation {} with unknown status [{}]", reservation.getId(), event.status());
        }
    }
}
