package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.TimeSlot;
import com.epam.edp.demo.dto_request.BookingWaiterRequest;
import com.epam.edp.demo.dto_request.UpdateRequestWaiter;
import com.epam.edp.demo.dto_response.BookingWaiterResponse;
import com.epam.edp.demo.exception.BadRequestException;
import com.epam.edp.demo.exception.ConflictException;
import com.epam.edp.demo.exception.ForbiddenException;
import com.epam.edp.demo.exception.UnprocessableException;
import com.epam.edp.demo.model.BookingWaiter;
import com.epam.edp.demo.repository.ReservationRepoWaiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ReservationWaiterService {

    private int visitor = 0;
    private final ReservationRepoWaiter reservationRepoWaiter;
    private final List<TimeSlot> timeSlots;
    private static final Logger log = LoggerFactory.getLogger(ReservationWaiterService.class);

    @Autowired
    public ReservationWaiterService(ReservationRepoWaiter reservationRepoWaiter) {
        this.reservationRepoWaiter = reservationRepoWaiter;

        // Initialize time slots
        this.timeSlots = new ArrayList<>();
        this.timeSlots.add(new TimeSlot("1", "10:30 a.m.", "12:00 p.m."));
        this.timeSlots.add(new TimeSlot("2", "12:15 p.m.", "1:45 p.m."));
        this.timeSlots.add(new TimeSlot("3", "2:00 p.m.", "3:30 p.m."));
        this.timeSlots.add(new TimeSlot("4", "3:45 p.m.", "5:15 p.m."));
        this.timeSlots.add(new TimeSlot("5", "5:30 p.m.", "7:00 p.m."));
        this.timeSlots.add(new TimeSlot("6", "7:15 p.m.", "8:45 p.m."));
        this.timeSlots.add(new TimeSlot("7", "9:00 p.m.", "10:30 p.m."));
    }

    private String findSlotIdByStartTime(String startTime) {
        // Convert to 24-hour format for comparison
        String normalizedStartTime = normalizeTime(startTime);

        for (TimeSlot slot : timeSlots) {
            String slotStartTime = normalizeTime(slot.getStartTime());
            if (slotStartTime.equals(normalizedStartTime)) {
                return slot.getSlotId();
            }
        }
        return "This time slot is not available";
    }

    private String findSlotIdByEndTime(String endTime) {
        // Convert to 24-hour format for comparison
        String normalizedStartTime = normalizeTime(endTime);

        for (TimeSlot slot : timeSlots) {
            String slotEndTime = normalizeTime(slot.getEndTime());
            if (slotEndTime.equals(normalizedStartTime)) {
                return slot.getSlotId();
            }
        }
        return "This time slot is not available";
    }

    private String getTimeSlotString(String slotId) {
        for (TimeSlot slot : timeSlots) {
            if (slot.getSlotId().equals(slotId)) {
                return slot.getStartTime() + " - " + slot.getEndTime();
            }
        }
        return "Unknown time slot";
    }

    private String normalizeTime(String time) {
        // Handle different time formats
        if (time.contains("a.m.") || time.contains("p.m.")) {
            // Convert from "10:30 a.m." format to "10:30" or "22:30"
            String[] parts = time.split(" ");
            String timePart = parts[0];
            boolean isPM = parts[1].equals("p.m.");

            String[] hourMinute = timePart.split(":");
            int hour = Integer.parseInt(hourMinute[0]);

            if (isPM && hour < 12) {
                hour += 12;
            } else if (!isPM && hour == 12) {
                hour = 0;
            }

            return String.format("%02d:%s", hour, hourMinute[1]);
        }

        // Already in 24-hour format like "12:15"
        return time;
    }

    public String fetchLocationIdFromWaiterTable(String waiterEmail) {
        return reservationRepoWaiter.findLocationIdFromWaiterTable(waiterEmail);
    }

    public String findStateOfOrder(String waiterEmail) {
        return reservationRepoWaiter.findLocationIdFromWaiterTable(waiterEmail);
    }

    public void checkValidations(BookingWaiterRequest request) {
        validateNotEmpty(request.getClientType(), "Validation error message");
        validateNotEmpty(request.getLocationId(), "Location ID is required");
        validateNotEmpty(request.getTableNumber(), "Table number is required");
        validateTableNumber(request.getTableNumber());
        validateNotEmpty(request.getDate(), "Date is required");
        validateNotEmpty(request.getGuestsNumber(), "Number of guests is required");
        validateGuestsNumber(request.getGuestsNumber());
        validateNotEmpty(request.getTimeFrom(), "Start time is required");
        validateDateFormat(request.getDate());
    }

    private void validateNotEmpty(String value, String errorMessage) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private void validateTableNumber(String tableNumber) {
        int tableNum = Integer.parseInt(tableNumber);
        if (tableNum < 1 || tableNum > 9) {
            throw new IllegalArgumentException("Table number must be between 1 and 9");
        }
    }

    private void validateGuestsNumber(String guestsNumber) {
        int guests = Integer.parseInt(guestsNumber);
        if (guests < 1) {
            throw new IllegalArgumentException("Number of guests must be greater than 0");
        }
        if (guests > 11) {
            throw new IllegalArgumentException("Number of guests must be less than 11");
        }
    }

    private void validateDateFormat(String date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd")
                .withResolverStyle(ResolverStyle.STRICT);
        try {
            LocalDate.parse(date, formatter);
            System.out.println("Date: " + date + " is in valid format");
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date is not in valid format");
        }
    }
    private void validateBookingDate(String date, String timeFrom) {
        try {
            // Parse the date
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate bookingDate = LocalDate.parse(date, dateFormatter);

            // Parse and normalize the time from format like "12:15 p.m."
            String normalizedTime = normalizeTime(timeFrom);
            String[] timeParts = normalizedTime.split(":");
            int hours = Integer.parseInt(timeParts[0]);
            int minutes = Integer.parseInt(timeParts[1]);

            // Create LocalDateTime for the reservation
            LocalDateTime reservationDateTime = LocalDateTime.of(bookingDate, LocalTime.of(hours, minutes));

            // Get current date and time in system default time zone
            ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));

            // Create ZonedDateTime for the reservation in the same time zone
            ZonedDateTime reservationZDT = reservationDateTime.atZone(ZoneId.of("Asia/Kolkata"));

            // Check if reservation is in the past
            if (reservationZDT.isBefore(now)) {
                log.warn("Attempted to book for a past time: {}", timeFrom);
                throw new IllegalArgumentException("Booking time cannot be in the past");
            }

            // Check if reservation is less than 30 minutes from now
            if (reservationZDT.isBefore(now.plusMinutes(30))) {
                log.warn("Attempted to book for a time less than 30 minutes from now: {}", timeFrom);
                throw new IllegalArgumentException("Booking time must be at least 30 minutes from now");
            }

            log.debug("Date/time validation passed for: {} {}", date, timeFrom);
        } catch (DateTimeParseException e) {
            log.error("Invalid date format: {}", date);
            throw new IllegalArgumentException("Invalid date format. Please use yyyy-MM-dd format");
        } catch (IllegalArgumentException e) {
            // Re-throw IllegalArgumentException
            throw e;
        } catch (Exception e) {
            log.error("Error validating booking date and time: {}", e.getMessage());
            throw new IllegalArgumentException("Invalid booking time format. Please check your time format.");
        }
    }

    public BookingWaiterResponse createReservationByWaiter(BookingWaiterRequest request, String waiterEmail) {
        try {
            validateWaiterAndRequest(request, waiterEmail);
            checkValidations(request);
            validateBookingDate(request.getDate(), request.getTimeFrom());

            String slotId = findSlotIdByStartTime(request.getTimeFrom());
            String slotIdEnd = findSlotIdByEndTime(request.getTimeTo());
            validateTimeSlots(slotId, slotIdEnd);

            String tableId = fetchTableId(request);
            request.setTableNumber(tableId);

            checkTableAvailability(request, slotId);

            String locationId = fetchLocationIdFromWaiterTable(waiterEmail);
            validateWaiterLocation(locationId, request.getLocationId());

            BookingWaiter booking = createBooking(request, waiterEmail, locationId, slotId);
            return buildResponse(request, booking, locationId, waiterEmail);
        } catch (IllegalArgumentException | ConflictException | UnprocessableException | ForbiddenException | BadRequestException e) {
            log.warn("Error during booking: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error creating booking", e);
            throw new RuntimeException("Error creating booking: " + e.getMessage(), e);
        }
    }

    private void validateWaiterAndRequest(BookingWaiterRequest request, String waiterEmail) {
        boolean waiterExists = reservationRepoWaiter.findWaiterExistORNot(waiterEmail);
        if (request.getClientType().equals("CUSTOMER") && request.getCustomerEmail().equals(waiterEmail)) {
            throw new ForbiddenException("Customer email and waiter email can not be the same");
        }
        if (!waiterExists) {
            throw new ForbiddenException("Only waiters allowed");
        }
        if (waiterEmail == null || waiterEmail.isEmpty()) {
            throw new BadCredentialsException("Error: Waiter not authenticated properly");
        }
        if (waiterEmail.equals(request.getCustomerEmail())) {
            throw new IllegalArgumentException("Customer email and waiter email can not be the same");
        }
    }

    private void validateTimeSlots(String slotId, String slotIdEnd) throws Exception {
        if (slotId.equals("This time slot is not available") || slotIdEnd.equals("This time slot is not available")) {
            throw new Exception("This time slot is not available");
        }
    }

    private String fetchTableId(BookingWaiterRequest request) {
        String tableId = reservationRepoWaiter.getTableId(request.getLocationId(), request.getTableNumber());
        log.warn("Table ID: {}", tableId);
        if (tableId == null) {
            throw new IllegalArgumentException("Table not found");
        }
        return tableId;
    }

    private void checkTableAvailability(BookingWaiterRequest request, String slotId) {
        boolean isAlreadyBooked = reservationRepoWaiter.isTableAlreadyBooked(
                request.getLocationId(),
                request.getTableNumber(),
                request.getDate(),
                slotId
        );
        log.info("Checking if table is booked: {}", isAlreadyBooked);
        if (isAlreadyBooked) {
            throw new ConflictException("This table is already booked for the selected date and time slot");
        }
    }

    private void validateWaiterLocation(String locationId, String requestLocationId) {
        if (!locationId.equals(requestLocationId)) {
            throw new UnprocessableException("Waiter is not assigned to the location");
        }
    }

    private BookingWaiter createBooking(BookingWaiterRequest request, String waiterEmail, String locationId, String slotId) {
        BookingWaiter booking = new BookingWaiter();
        booking.setStatus("Reserved");
        booking.setReservationId(UUID.randomUUID().toString());
        booking.setTableId(request.getTableNumber());
        booking.setCustomerEmail(request.getClientType().equals("CUSTOMER") ? request.getCustomerEmail() : "visitor@gmail.com");
        booking.setSlotId(slotId);
        booking.setDate(request.getDate());
        booking.setWaiterEmail(waiterEmail);
        booking.setLocationId(locationId);
        booking.setNumberOfGuests(request.getGuestsNumber());
        return reservationRepoWaiter.createBooking(booking);
    }

    private BookingWaiterResponse buildResponse(BookingWaiterRequest request, BookingWaiter booking, String locationId, String waiterEmail) {
        String locationAddress = reservationRepoWaiter.getLocationAddress(locationId);
        log.info("Location Address: {}", locationAddress);
        if (locationAddress.equals("Unknown Location")) {
            throw new IllegalArgumentException("Invalid location ID");
        }

        String userName = request.getClientType().equals("CUSTOMER") ?
                reservationRepoWaiter.findUserNameFromEmail(request.getCustomerEmail()) : "";
        String waiterName = reservationRepoWaiter.findUserNameFromEmail(waiterEmail);

        BookingWaiterResponse response = new BookingWaiterResponse();
        response.setId(booking.getReservationId());
        response.setStatus(booking.getStatus());
        response.setLocationAddress(locationAddress);
        response.setDate(booking.getDate());
        response.setTimeSlot(getTimeSlotString(booking.getSlotId()));
        response.setGuestsNumber(booking.getNumberOfGuests());
        response.setTableNumber(request.getTableNumber());
        response.setFeedbackId("1");

        String preOrderDishes = request.getClientType().equals("CUSTOMER") ?
                reservationRepoWaiter.findNumberOfDishesOfOrder(request.getCustomerEmail()) : "0";
        response.setPreOrder(preOrderDishes);

        if (request.getClientType().equals("CUSTOMER")) {
            response.setUserInfo(request.getClientType() + " " + userName);
        } else if (request.getClientType().equals("VISITOR")) {
            visitor++;
            response.setUserInfo(waiterName + " (Visitor " + visitor + ")");
        }

        log.info("Booking created successfully: {}", booking.getReservationId());
        return response;
    }

    public String updateReservationByWaiter(UpdateRequestWaiter request) {
        String email = request.getCustomerEmail();
        String slotId = findSlotIdByStartTime(request.getTimeFrom());
        String slotIdEnd = findSlotIdByEndTime(request.getTimeTo());
        String tableNumber = request.getTableId();
        String date = request.getDate();
        String response=reservationRepoWaiter.updateBooking(email, slotId, tableNumber, date);
        if (!response.equals("Reservation Updated")) {
            throw new BadRequestException("Error in reservation updation: Not Updated");
        }
        return response;
    }

}
