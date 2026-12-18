package com.restaurantpos.pos_backend.service;

import com.restaurantpos.pos_backend.dto.CreateReservationRequest;
import com.restaurantpos.pos_backend.dto.ReservationResponse;
import com.restaurantpos.pos_backend.dto.UpdateReservationStatusRequest;
import com.restaurantpos.pos_backend.entity.Reservation;
import com.restaurantpos.pos_backend.entity.ReservationStatus;
import com.restaurantpos.pos_backend.exception.ResourceNotFoundException;
import com.restaurantpos.pos_backend.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final PushNotificationService pushNotificationService;

    public ReservationResponse create(CreateReservationRequest request) {
        String externalRef = request.getExternalRef() == null || request.getExternalRef().isBlank()
                ? null : request.getExternalRef().trim();
        if (externalRef != null) {
            Optional<Reservation> existing = reservationRepository.findByExternalRef(externalRef);
            if (existing.isPresent()) {
                // A retry from the website of a reservation that already arrived.
                return toResponse(existing.get());
            }
        }

        Reservation reservation = new Reservation();
        reservation.setCustomerName(request.getCustomerName());
        reservation.setEmail(request.getEmail());
        reservation.setPhone(request.getPhone());
        reservation.setReservationDate(request.getReservationDate());
        reservation.setReservationTime(request.getReservationTime());
        reservation.setPartySize(request.getPartySize());
        reservation.setNotes(request.getNotes());
        reservation.setExternalRef(externalRef);
        Reservation saved = reservationRepository.save(reservation);

        // Never let a notification failure roll back the reservation itself.
        String body = saved.getCustomerName() + " — " + saved.getPartySize() + " guests on "
                + saved.getReservationDate() + " at " + saved.getReservationTime();
        OrderService.runAfterCommit(() -> {
            try {
                pushNotificationService.sendToAllDevices("New Reservation", body);
            } catch (Exception e) {
                log.warn("Failed to send push notification for reservation {}: {}", saved.getId(), e.getMessage());
            }
        });

        return toResponse(saved);
    }

    // Confirmed and cancelled reservations are deleted automatically once
    // their day has passed — staff no longer need them, the app's list stays
    // short, and customers' names and phone numbers aren't kept longer than
    // necessary (DSGVO). PENDING ones are kept so nothing gets overlooked.
    // Runs every hour, so it also catches up right after a restart.
    @Scheduled(cron = "0 5 * * * *")
    public void deletePastReservations() {
        long deleted = reservationRepository.deleteByStatusInAndReservationDateBefore(
                List.of(ReservationStatus.CONFIRMED, ReservationStatus.CANCELLED), LocalDate.now());
        if (deleted > 0) {
            log.info("Deleted {} past confirmed/cancelled reservation(s)", deleted);
        }
    }

    public List<ReservationResponse> getAll(ReservationStatus status) {
        List<Reservation> reservations = (status != null)
                ? reservationRepository.findByStatus(status)
                : reservationRepository.findAllByOrderByReservationDateAscReservationTimeAsc();

        return reservations.stream().map(this::toResponse).toList();
    }

    public ReservationResponse updateStatus(Long id, UpdateReservationStatusRequest request) {
        Reservation reservation = findById(id);
        reservation.setStatus(request.getStatus());
        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved);
    }

    public void delete(Long id) {
        Reservation reservation = findById(id);
        reservationRepository.delete(reservation);
    }

    private Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    private ReservationResponse toResponse(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getCustomerName(),
                r.getEmail(),
                r.getPhone(),
                r.getReservationDate(),
                r.getReservationTime(),
                r.getPartySize(),
                r.getNotes(),
                r.getStatus(),
                r.getCreatedAt()
        );
    }
}