package com.epam.edp.demo.service_implementation;

import com.epam.edp.demo.dto_response.ReservationResponse;
import com.epam.edp.demo.dto.Slot;
import com.epam.edp.demo.dto.TimeSlot;
import com.epam.edp.demo.exception.UnauthorizedException;
import com.epam.edp.demo.model.Locations;
import com.epam.edp.demo.model.Reservations;
import com.epam.edp.demo.repository.GetReservationRepository;
import com.epam.edp.demo.service.GetReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Service
public class GetReservationServiceImplementation implements GetReservationService {
    private static final Logger LOG = LoggerFactory.getLogger(GetReservationServiceImplementation.class);

    @Autowired
    private GetReservationRepository getReservationRepository;

    private final Slot slotManager = new Slot();

    private static final ZoneId istZone = ZoneId.of("Asia/Kolkata");

    @Override
    public List<ReservationResponse> getReservationsForUser(String email) {
        if (email == null || email.isEmpty()) {
            throw new UnauthorizedException("Email doesn't exist");
        }
        LOG.info("Getting reservations for user: {}", email);

        List<Reservations> reservations = getReservationRepository.findReservationsByEmail(email);
        LOG.info("Found {} raw reservations for user: {}", reservations.size(), email);

        // Get current date and time in IST
        LocalDate currentDate = LocalDate.now(istZone);
        LocalTime currentTime = LocalTime.now(istZone);
        LOG.info("Current date: {}, Current time: {}", currentDate, currentTime);

        List<ReservationResponse> responses = new ArrayList<>();

        for (Reservations reservation : reservations) {
            LOG.info("Processing reservation: ID={}, Status={}, Date={}, SlotId={}",
                    reservation.getReservationId(),
                    reservation.getStatus(),
                    reservation.getDate(),
                    reservation.getSlotId());

            // Check and update status if needed
            String updatedStatus = determineReservationStatus(reservation, currentDate, currentTime);

            // If status changed, update in database
            if (updatedStatus != null && !updatedStatus.equals(reservation.getStatus())) {
                LOG.info("Updating reservation {} status from {} to {}",
                        reservation.getReservationId(), reservation.getStatus(), updatedStatus);
                reservation.setStatus(updatedStatus);

                // Persist the updated status
                try {
                    getReservationRepository.updateReservationStatus(reservation.getReservationId(), updatedStatus);
                } catch (Exception e) {
                    LOG.error("Failed to update reservation status in database: {}", e.getMessage(), e);
                    // Continue processing even if database update fails
                }
            } else {
                LOG.info("No status update needed for reservation {}", reservation.getReservationId());
            }

            ReservationResponse response = buildReservationResponse(reservation);
            responses.add(response);
        }

        LOG.info("Returning {} processed reservations for user: {}", responses.size(), email);
        return responses;
    }

    /**
     * Determines if a reservation status should be updated based on its scheduled time
     * @param reservation The reservation to check
     * @param currentDate The current date
     * @param currentTime The current time
     * @return Updated status string if status should change, null otherwise
     */
    private String determineReservationStatus(Reservations reservation, LocalDate currentDate, LocalTime currentTime) {
        try {
            if ("Cancelled".equals(reservation.getStatus()) || "Finished".equals(reservation.getStatus())) {
                LOG.debug("Reservation {} already has final status: {}",
                        reservation.getReservationId(), reservation.getStatus());
                return null;
            }

            LocalDate reservationDate;
            try {
                reservationDate = LocalDate.parse(reservation.getDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                LOG.debug("Reservation date: {}", reservationDate);
            } catch (DateTimeParseException e) {
                LOG.error("Error parsing reservation date: {}", reservation.getDate(), e);
                return null;
            }

            if (reservationDate.isBefore(currentDate)) {
                LOG.info("Reservation {} date {} is in the past (current date: {}), marking as Finished",
                        reservation.getReservationId(), reservationDate, currentDate);
                return "Finished";
            }

            if (reservationDate.isEqual(currentDate)) {
                LOG.debug("Reservation {} is today, checking time slot", reservation.getReservationId());

                TimeSlot timeSlot = slotManager.getSlotById(reservation.getSlotId());
                if (timeSlot == null) {
                    LOG.warn("Cannot find time slot with ID: {}", reservation.getSlotId());
                    return null;
                }

                LocalTime endTime = parseTimeString(timeSlot.getEndTime());
                if (endTime == null) {
                    LOG.warn("Cannot parse end time: {}", timeSlot.getEndTime());
                    return null;
                }

                LOG.debug("Reservation end time: {}, Current time: {}", endTime, currentTime);

                if (currentTime.isAfter(endTime)) {
                    LOG.info("Reservation {} time slot has ended (end time: {}, current time: {}), marking as Finished",
                            reservation.getReservationId(), endTime, currentTime);
                    return "Finished";
                }
            }

            return null;

        } catch (Exception e) {
            LOG.error("Error determining reservation status: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Parse time string in format like "10:30 a.m." to LocalTime
     * Using the same logic as in CustomerReservationServiceImplementation
     */
    private LocalTime parseTimeString(String timeString) {
        try {
            LOG.debug("Parsing time string: {}", timeString);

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

                LocalTime result = LocalTime.of(hour, minute);
                LOG.debug("Parsed time string {} to {}", timeString, result);
                return result;
            } else {
                LocalTime result = LocalTime.parse(timeString);
                LOG.debug("Parsed time string {} to {}", timeString, result);
                return result;
            }
        } catch (Exception e) {
            LOG.error("Error parsing time string: {}", timeString, e);
            return null;
        }
    }

    /**
     * Builds a ReservationResponse from a Reservations entity
     */
    private ReservationResponse buildReservationResponse(Reservations reservation) {
        ReservationResponse response = new ReservationResponse();

        try {
            response.setId(reservation.getReservationId());
            response.setStatus(reservation.getStatus() != null ? reservation.getStatus() : "Unknown");
            setLocationAddress(response, reservation);
            response.setDate(reservation.getDate() != null ? reservation.getDate() : "Date not available");
            setTimeSlot(response, reservation);

            response.setPreOrder("NA");

            response.setGuestsNumber(reservation.getNumberOfGuests());

        }
        catch (Exception e) {
            LOG.error("Error building reservation response for ID {}: {}",
                    reservation.getReservationId(), e.getMessage(), e);
        }

        return response;
    }

    /**
     * Sets the location address in the response
     */
    private void setLocationAddress(ReservationResponse response, Reservations reservation) {
        if (reservation.getLocationId() == null) {
            response.setLocationAddress("Location not specified");
            return;
        }

        try {
            Locations location = getReservationRepository.getLocationById(reservation.getLocationId());
            if (location != null && location.getAddress() != null) {
                response.setLocationAddress(location.getAddress());
            } else {
                response.setLocationAddress("Location not available");
            }
        } catch (Exception e) {
            LOG.warn("Error getting location for ID {}: {}",
                    reservation.getLocationId(), e.getMessage());
            response.setLocationAddress("Error retrieving location");
        }
    }

    /**
     * Sets the time slot in the response
     */
    private void setTimeSlot(ReservationResponse response, Reservations reservation) {
        if (reservation.getSlotId() == null) {
            response.setTimeSlot("Time not specified");
            return;
        }
        try {
            TimeSlot slot = slotManager.getSlotById(reservation.getSlotId());
            if (slot != null) {
                String timeSlot = formatTimeSlot(slot.getStartTime(), slot.getEndTime());
                response.setTimeSlot(timeSlot);
            } else {
                response.setTimeSlot("Time not available");
            }
        } catch (Exception e) {
            LOG.warn("Error getting slot for ID {}: {}",
                    reservation.getSlotId(), e.getMessage());
            response.setTimeSlot("Error retrieving time slot");
        }
    }
    /**
     * Formats the time slot string
     */
    private String formatTimeSlot(String startTime, String endTime) {
        if (startTime == null || endTime == null) {
            return "Time not available";
        }
        return startTime + " - " + endTime;
    }
}