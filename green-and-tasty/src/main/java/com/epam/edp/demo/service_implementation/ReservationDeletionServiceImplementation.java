package com.epam.edp.demo.service_implementation;

import com.epam.edp.demo.dto.Slot;
import com.epam.edp.demo.dto.TimeSlot;
import com.epam.edp.demo.exception.BadRequestException;
import com.epam.edp.demo.exception.ConflictException;
import com.epam.edp.demo.exception.ForbiddenException;
import com.epam.edp.demo.exception.UnprocessableException;
import com.epam.edp.demo.model.Reservations;
import com.epam.edp.demo.repository.ReservationDeletionRepository;
import com.epam.edp.demo.service.ReservationDeletionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

@Service
public class ReservationDeletionServiceImplementation implements ReservationDeletionService {
    private static final Logger LOG = LoggerFactory.getLogger(ReservationDeletionServiceImplementation.class);

    @Autowired
    private ReservationDeletionRepository reservationDeletionRepository;

    private final Slot slotManager = new Slot();

    /**
     * Cancel a reservation
     * @param reservationId The reservation ID
     * @param userEmail The email of the user attempting to cancel
     * @return Map containing response message and status
     */
    @Override
    public Map<String, String> cancelReservation(String reservationId, String userEmail) {
        LOG.info("Attempting to cancel reservation {} by user {}", reservationId, userEmail);
        Map<String, String> response = new HashMap<>();

        if (userEmail == null || userEmail.isEmpty()) {
            LOG.warn("User not authenticated properly");

            throw new ForbiddenException("User not Authenticatred properly");
        }

        Reservations reservation = reservationDeletionRepository.getReservationById(reservationId);

        if (reservation == null) {
            LOG.warn("Reservation not found: {}", reservationId);
            throw  new BadRequestException("Reservation not found");
        }

        String customerEmail = reservation.getCustomerEmail();
        String waiterEmail = reservation.getWaiterEmail();

        if (!userEmail.equals(customerEmail) && !userEmail.equals(waiterEmail)) {
            LOG.warn("User {} not authorized to cancel reservation {}", userEmail, reservationId);
            throw new ForbiddenException("You are not authorized to cancel this reservation");
        }

        String currentStatus = reservation.getStatus();
        if ("Cancelled".equals(currentStatus)) {
            LOG.info("Reservation {} is already cancelled", reservationId);

            throw new ConflictException("Reservation is already cancelled");
        }

        if (!isValidCancellationTime(reservation.getDate(), reservation.getSlotId())) {
            LOG.warn("Cancellation rejected: less than 30 minutes before reservation time");
            throw new UnprocessableException("Reservations can only be cancelled at least 30 minutes before the scheduled time");
        }

        boolean success = reservationDeletionRepository.cancelReservation(reservationId, "Cancelled");
        if (!success) {
            LOG.error("Failed to cancel reservation {}", reservationId);

            throw new RuntimeException("Failed to cancel reservation");

        }

        LOG.info("Successfully cancelled reservation {}", reservationId);
        response.put("message", "Reservation cancelled successfully");
        response.put("status", "OK");
        return response;
    }

    private boolean isValidCancellationTime(String reservationDate, String slotId) {
        try {
            ZoneId istZone = ZoneId.of("Asia/Kolkata");  // IST timezone
            ZonedDateTime istNow = ZonedDateTime.now(istZone);
            LocalDateTime now = istNow.toLocalDateTime();
            LOG.info("Current time: {}", now);

            LocalDate bookingDate = LocalDate.parse(reservationDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            LOG.info("Booking date: {}", bookingDate);

            if (bookingDate.isAfter(now.toLocalDate())) {
                LOG.info("Booking is for a future date, cancellation allowed");
                return true;
            }

            if (bookingDate.isBefore(now.toLocalDate())) {
                LOG.info("Booking is for a past date, cancellation not allowed");
                return false;
            }

            TimeSlot timeSlot = slotManager.getSlotById(slotId);

            if (timeSlot == null) {
                LOG.error("Invalid slot ID: {}", slotId);
                return false;
            }

            String slotStartTime = timeSlot.getStartTime();
            LOG.info("Slot start time string: {}", slotStartTime);

            LocalTime reservationTime = parseTimeString(slotStartTime);
            if (reservationTime == null) {
                LOG.error("Failed to parse reservation time");
                return false;
            }

            LOG.info("Parsed reservation time: {}", reservationTime);

            LocalDateTime reservationDateTime = LocalDateTime.of(bookingDate, reservationTime);
            LOG.info("Reservation datetime: {}", reservationDateTime);

            long minutesUntilReservation = Duration.between(now, reservationDateTime).toMinutes();
            LOG.info("Minutes until reservation: {}", minutesUntilReservation);

            boolean isValid = minutesUntilReservation >= 30;
            LOG.info("Is valid cancellation time: {}", isValid);

            return isValid;

        } catch (DateTimeParseException e) {
            LOG.error("Error parsing date/time: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            LOG.error("Error checking cancellation time: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Parse time string in format like "10:30 a.m." to LocalTime
     * @param timeString The time string to parse
     * @return LocalTime object or null if parsing fails
     */
    private LocalTime parseTimeString(String timeString) {
        try {
            if (timeString.contains("a.m.") || timeString.contains("p.m.")) {
                String[] parts = timeString.split(" ");
                String timePart = parts[0];
                boolean isPM = parts[1].equals("p.m.");

                String[] hourMinute = timePart.split(":");
                int hour = Integer.parseInt(hourMinute[0]);
                int minute = Integer.parseInt(hourMinute[1]);

                if (isPM && hour < 12) {
                    hour += 12;
                } else if (!isPM && hour == 12) {
                    hour = 0;
                }

                return LocalTime.of(hour, minute);
            } else {
                return LocalTime.parse(timeString);
            }
        } catch (Exception e) {
            LOG.error("Error parsing time string: {}", timeString, e);
            return null;
        }
    }
}