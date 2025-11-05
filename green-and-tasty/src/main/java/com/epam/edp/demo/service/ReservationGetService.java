package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.TimeSlot;
import com.epam.edp.demo.dto_response.ReservationGetResponse;
import com.epam.edp.demo.exception.ConflictException;
import com.epam.edp.demo.exception.UnauthorizedException;
import com.epam.edp.demo.model.Reservations;
import com.epam.edp.demo.repository.ReservationGetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ReservationGetService {
    int visitor = 0;
    private static final Logger LOG = LoggerFactory.getLogger(ReservationGetService.class);

    private final ReservationGetRepository reservationRepository;
    private String visitorEmail="visitor@gmail.com";
    @Autowired
    public ReservationGetService(ReservationGetRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    /**
     * Gets all reservations for a specific user.
     *
     * @param email The user's email
     * @return List of reservation responses
     */

    public List<ReservationGetResponse> getReservationsForUser(String email) {
        validateEmail(email);
        logEnvironmentVariables();

        List<Reservations> reservations = fetchReservations(email);
        return processReservations(reservations, email);
    }

    private void validateEmail(String email) {
        if (email == null || email.isEmpty()) {
            LOG.warn("Email not found in token claims");
            throw new UnauthorizedException("User email not found in token");
        }
    }

    private void logEnvironmentVariables() {
        LOG.info("Environment variables:");
        LOG.info("reservation_table: {}", System.getenv("reservation_table"));
        LOG.info("location_table: {}", System.getenv("location_table"));
    }

    private List<Reservations> fetchReservations(String email) {
        List<Reservations> reservations = reservationRepository.findReservationsByEmail(email);
        LOG.info("Raw reservations found: {}", reservations.size());
        return reservations;
    }

    private List<ReservationGetResponse> processReservations(List<Reservations> reservations, String email) {
        List<ReservationGetResponse> responses = new ArrayList<>();
        for (Reservations reservation : reservations) {
            try {
                responses.add(createReservationResponse(reservation, email));
            } catch (Exception e) {
                LOG.error("Error processing reservation {}: {}", reservation.getReservationId(), e.getMessage(), e);
                throw new RuntimeException("Error retrieving reservations: " + e.getMessage());
            }
        }
        LOG.info("Found {} reservations for user: {}", responses.size(), email);
        return responses;
    }

    private ReservationGetResponse createReservationResponse(Reservations reservation, String email) {
        ReservationGetResponse response = new ReservationGetResponse();
        response.setId(reservation.getReservationId());
        response.setStatus(reservation.getStatus());
        response.setGuestsNumber(String.valueOf(reservation.getNumberOfGuests()));
        response.setTableNumber(reservationRepository.getTableNumber(reservation.getLocationId(), reservation.getTableId()));
        response.setPreOrder(determinePreOrder(reservation));
        response.setFeedbackId("1");
        response.setUserInfo(determineUserInfo(reservation, email));
        response.setLocationAddress(fetchLocationAddress(email));
        response.setTimeSlot(determineTimeSlot(reservation));
        response.setDate(determineDate(reservation));
        return response;
    }

    private String determinePreOrder(Reservations reservation) {
        String customerEmail = reservation.getCustomerEmail();
        return customerEmail.equals(visitorEmail) ? "0" : reservationRepository.findNumberOfDishesOfOrder(customerEmail);
    }

    private String determineUserInfo(Reservations reservation, String email) {
        String customerEmail = reservation.getCustomerEmail();
        if (!customerEmail.equals(visitorEmail)) {
            return reservationRepository.findUserNameFromEmail(customerEmail);
        } else {
            visitor++;
            return reservationRepository.findUserNameFromEmail(email) + " (Visitor " + visitor + ")";
        }
    }

    private String fetchLocationAddress(String email) {
        String locationId = reservationRepository.findLocationIdFromWaiterTable(email);
        return reservationRepository.getLocationAddress(locationId);
    }

    private String determineTimeSlot(Reservations reservation) {
        if (reservation.getSlotId() == null) {
            return "Time not specified";
        }
        try {
            TimeSlot slot = reservationRepository.getSlotById(reservation.getSlotId());
            if (slot != null) {
                return formatTimeSlot(slot.getStartTime(), slot.getEndTime());
            } else {
                LOG.warn("Slot not found for ID: {}", reservation.getSlotId());
                return "Time not available";
            }
        } catch (Exception e) {
            LOG.warn("Error getting slot for ID {}: {}", reservation.getSlotId(), e.getMessage());
            return "Error retrieving time slot";
        }
    }

    private String determineDate(Reservations reservation) {
        if (reservation.getDate() != null && !reservation.getDate().isEmpty()) {
            return reservation.getDate();
        }
        return extractDateFromSlot(reservation);
    }

    private String extractDateFromSlot(Reservations reservation) {
        try {
            if (reservation.getSlotId() != null) {
                TimeSlot slot = reservationRepository.getSlotById(reservation.getSlotId());
                if (slot != null && slot.getStartTime() != null && slot.getStartTime().contains("T")) {
                    return slot.getStartTime().split("T")[0];
                }
            }
        } catch (Exception e) {
            LOG.warn("Error extracting date from slot: {}", e.getMessage());
        }
        return "Date not available";
    }


    private String formatTimeSlot(String startTime, String endTime) {
        try {
            if (startTime == null || endTime == null) {
                return "Time not available";
            }

            // Extract time portion from ISO format
            String startTimeFormatted = startTime.contains("T") ?
                    startTime.split("T")[1].substring(0, 5) : startTime;

            String endTimeFormatted = endTime.contains("T") ?
                    endTime.split("T")[1].substring(0, 5) : endTime;

            return startTimeFormatted + " - " + endTimeFormatted;
        } catch (Exception e) {
            LOG.warn("Error formatting time slot from startTime: {} and endTime: {}", startTime, endTime, e);
            throw new IllegalArgumentException ("Unknown time slot",e);
        }
    }
}
