package com.epam.edp.demo.service_implementation;

import com.epam.edp.demo.dto.Slot;
import com.epam.edp.demo.dto.TimeSlot;
import com.epam.edp.demo.dto_request.CustomerBookingRequest;
import com.epam.edp.demo.dto_request.CustomerBookingUpdateRequest;
import com.epam.edp.demo.dto_response.CustomerBookingResponse;
import com.epam.edp.demo.exception.BadRequestException;
import com.epam.edp.demo.exception.ConflictException;
import com.epam.edp.demo.exception.UnprocessableException;
import com.epam.edp.demo.model.Reservations;
import com.epam.edp.demo.repository.CustomerReservationRepository;
import com.epam.edp.demo.service.CustomerReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class CustomerReservationServiceImplementation implements CustomerReservationService {
    private static final Logger log = LoggerFactory.getLogger(CustomerReservationServiceImplementation.class);

    private final CustomerReservationRepository bookingRepository;

    private final List<TimeSlot> timeSlots;

    public CustomerReservationServiceImplementation(CustomerReservationRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
        this.timeSlots = new Slot().getTimeSlotList();
    }

    public CustomerBookingResponse createBooking(CustomerBookingRequest request, String customerEmail) {
        log.info("Create booking request for customer {}", customerEmail);

        validateRequest(request);
        validateBookingDate(request.getDate());

        String slotId = findSlotIdByStartTime(request.getTimeFrom());
        String slotIdEnd = findSlotIdByEndTime(request.getTimeTo());

        validateSlotIds(slotId, slotIdEnd);

        String tableId = getValidTableId(request);
        String waiterEmail = getAvailableWaiter(request, slotId);
        String secretCode = generateSecretCode();

        checkTableAvailability(request, tableId, slotId);
        String locationAddress = getValidLocationAddress(request.getLocationId());

        Reservations booking = buildReservation(request, customerEmail, tableId, slotId, waiterEmail, secretCode);
        Reservations savedBooking = bookingRepository.createBooking(booking);

        return buildBookingResponse(savedBooking, locationAddress);
    }

    public CustomerBookingResponse updateBooking(String reservationId, CustomerBookingUpdateRequest request, String customerEmail) {
        log.info("Updating booking {} for customer: {}", reservationId, customerEmail);

        Reservations existingBooking = getValidatedExistingBooking(reservationId, customerEmail);

        String newDate = getValidatedNewDate(request.getDate(), existingBooking.getDate());
        String newGuestsNumber = getValidatedGuestsNumber(request.getGuestsNumber(), existingBooking.getNumberOfGuests());
        String newSlotId = getValidatedSlotId(request.getTimeFrom(), request.getTimeTo(), existingBooking.getSlotId());

        String tableId = existingBooking.getTableId();
        String locationId = existingBooking.getLocationId();
        String tableNumber = bookingRepository.getTableNumber(locationId, tableId);

        validateTableCapacity(locationId, tableNumber, newGuestsNumber);
        checkTableBookingConflict(locationId, tableId, newDate, newSlotId, reservationId);

        String waiterEmail = getWaiterIfSlotChanged(existingBooking, newDate, newSlotId, locationId);

        existingBooking.setDate(newDate);
        existingBooking.setSlotId(newSlotId);
        existingBooking.setNumberOfGuests(newGuestsNumber);
        existingBooking.setWaiterEmail(waiterEmail);

        Reservations updatedBooking = bookingRepository.updateBooking(existingBooking);
        String locationAddress = bookingRepository.getLocationAddress(locationId);

        return buildCustomerBookingResponse(updatedBooking, locationAddress, newSlotId);
    }


    // ACTUAL HELPER

    public void validateDateFormatAndFuture(String dateStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
        try {
            LocalDate date = LocalDate.parse(dateStr, formatter);
            if (date.isBefore(LocalDate.now().plusDays(1))) {
                throw new BadRequestException("Booking date cannot be in the past");
            }
        } catch (DateTimeParseException e) {
            throw new BadRequestException("Invalid date format");
        }
    }

    public String getValidatedGuestsNumber(String inputGuests) {
        if (inputGuests == null || inputGuests.trim().isEmpty()) {
            throw new BadRequestException("Guests number is required");
        }
        try {
            int guests = Integer.parseInt(inputGuests);
            if (guests < 1) {
                throw new BadRequestException("Number of guests must be greater than 0");
            }
            return inputGuests;
        } catch (NumberFormatException e) {
            throw new BadRequestException("Number of guests must be a valid number");
        }
    }


    public String getValidatedSlotId(String timeFrom, String timeTo) {
        if (timeFrom == null || timeFrom.trim().isEmpty()) {
            throw new BadRequestException("Start time is required");
        }

        String slotIdStart = findSlotIdByStartTime(timeFrom);
        if (timeTo != null && !timeTo.trim().isEmpty()) {
            String slotIdEnd = findSlotIdByEndTime(timeTo);
            if (!slotIdStart.equals(slotIdEnd)) {
                throw new BadRequestException("Can only book for 90 minutes within a given slot");
            }
        }

        return slotIdStart;
    }

    public void validateTableCapacity(String locationId, String tableNumber, String guestsNumber) {
        if (!bookingRepository.hasTableSufficientCapacity(locationId, tableNumber, guestsNumber)) {
            throw new BadRequestException("This table does not have sufficient capacity for " + guestsNumber + " guests");
        }
    }

    public void checkTableBookingConflict(String locationId, String tableId, String date, String slotId, String excludeReservationId) {
        boolean isBooked = bookingRepository.isTableAlreadyBookedExcludingCurrent(locationId, tableId, date, slotId, excludeReservationId);
        if (isBooked) {
            throw new ConflictException("This table is already booked for the selected date and time slot");
        }
    }

    public String getAvailableWaiter(String locationId, String date, String slotId) {
        String waiterEmail = bookingRepository.findAvailableWaiterForSlot(locationId, date, slotId);
        if (waiterEmail == null) {
            throw new UnprocessableException("No waiters available for this location at the requested time");
        }
        return waiterEmail;
    }
    public boolean isNullOrEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }



    private void validateRequest(CustomerBookingRequest request) {
        if (isNullOrEmpty(request.getLocationId())) {
            throw new BadRequestException("Location ID is required");
        }
        if (!bookingRepository.isLocationExist(request.getLocationId())) {
            throw new BadRequestException("Invalid location Id");
        }
        if (isNullOrEmpty(request.getTableNumber())) {
            throw new BadRequestException("Table number is required");
        }
        if (!bookingRepository.isTableValidForLocation(request.getLocationId(), request.getTableNumber())) {
            throw new BadRequestException("Invalid table number for this location");
        }
        if (isNullOrEmpty(request.getDate())) {
            throw new BadRequestException("Date is required");
        }
        validateDateFormat(request.getDate());
        if (isNullOrEmpty(request.getGuestsNumber())) {
            throw new BadRequestException("Number of guests is required");
        }
        validateGuestNumber(request.getGuestsNumber());
        if (isNullOrEmpty(request.getTimeFrom())) {
            throw new BadRequestException("Start time is required");
        }
    }

    private void validateDateFormat(String date) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd")
                    .withResolverStyle(ResolverStyle.STRICT);
            LocalDate.parse(date, formatter);
            log.info("Date: {} is in valid format", date);
        } catch (DateTimeParseException e) {
            throw new BadRequestException("Invalid date");
        }
    }

    private void validateGuestNumber(String guestsNumber) {
        try {
            int guests = Integer.parseInt(guestsNumber);
            if (guests < 1) {
                throw new BadRequestException("Invalid number of guests");
            }
        } catch (NumberFormatException e) {
            throw new BadRequestException("Number of guests must be a valid number");
        }
    }

    private void validateSlotIds(String slotId, String slotIdEnd) {
        if (slotId == null || slotIdEnd == null) {
            throw new BadRequestException("Invalid time slot; must be a single 90-minute block");
        }
        if (!slotId.equals(slotIdEnd)) {
            throw new BadRequestException("Can Only Book For 90 minutes within given slot");
        }
    }

    private String getValidTableId(CustomerBookingRequest request) {
        String tableId = bookingRepository.getTableId(request.getLocationId(), request.getTableNumber());
        if (tableId == null) {
            throw new BadRequestException("Could not find table ID for the given table number");
        }
        if (!bookingRepository.hasTableSufficientCapacity(request.getLocationId(), request.getTableNumber(), request.getGuestsNumber())) {
            throw new BadRequestException("This table does not have sufficient capacity for " + request.getGuestsNumber() + " guests");
        }
        return tableId;
    }

    private String getAvailableWaiter(CustomerBookingRequest request, String slotId) {
        String waiterEmail = bookingRepository.findAvailableWaiterForSlot(request.getLocationId(), request.getDate(), slotId);
        if (waiterEmail == null) {
            throw new UnprocessableException("No waiters available for this location");
        }
        return waiterEmail;
    }

    private void checkTableAvailability(CustomerBookingRequest request, String tableId, String slotId) {
        boolean isAlreadyBooked = bookingRepository.isTableAlreadyBooked(
                request.getLocationId(), tableId, request.getDate(), slotId
        );
        if (isAlreadyBooked) {
            throw new ConflictException("This table is already booked for the selected date and time slot");
        }
    }

    private String getValidLocationAddress(String locationId) {
        String address = bookingRepository.getLocationAddress(locationId);
        if ("Unknown Location".equals(address)) {
            throw new BadRequestException("Invalid location ID");
        }
        return address;
    }

    private Reservations buildReservation(CustomerBookingRequest request, String customerEmail,
                                          String tableId, String slotId, String waiterEmail, String secretCode) {
        Reservations booking = new Reservations();
        booking.setReservationId(UUID.randomUUID().toString());
        booking.setTableId(tableId);
        booking.setCustomerEmail(customerEmail);
        booking.setStatus("Reserved");
        booking.setSlotId(slotId);
        booking.setDate(request.getDate());
        booking.setWaiterEmail(waiterEmail);
        booking.setLocationId(request.getLocationId());
        booking.setNumberOfGuests(request.getGuestsNumber());
        booking.setSecretCode(secretCode);
        return booking;
    }

    private CustomerBookingResponse buildBookingResponse(Reservations savedBooking, String locationAddress) {
        CustomerBookingResponse response = new CustomerBookingResponse();
        response.setId(savedBooking.getReservationId());
        response.setStatus(savedBooking.getStatus());
        response.setLocationAddress(locationAddress);
        response.setDate(savedBooking.getDate());
        response.setTimeSlot(getTimeSlotString(savedBooking.getSlotId()));
        response.setGuestsNumber(savedBooking.getNumberOfGuests());
        log.info("Booking created successfully: {}", savedBooking.getReservationId());
        return response;
    }

    private Reservations getValidatedExistingBooking(String reservationId, String customerEmail) {
        Reservations existingBooking = bookingRepository.getBookingById(reservationId);

        if (existingBooking == null) {
            throw new BadRequestException("Booking not found with ID: " + reservationId);
        }

        if (!existingBooking.getCustomerEmail().equals(customerEmail)) {
            throw new BadRequestException("You are not authorized to update this booking");
        }

        if (!"Reserved".equals(existingBooking.getStatus())) {
            throw new BadRequestException("This booking cannot be updated because its status is: " + existingBooking.getStatus());
        }

        return existingBooking;
    }

    private String getValidatedNewDate(String inputDate, String fallbackDate) {
        if (inputDate != null && !inputDate.trim().isEmpty()) {
            validateDateFormatAndFuture(inputDate);
            return inputDate;
        }
        return fallbackDate;
    }

    private String getValidatedGuestsNumber(String inputGuests, String fallbackGuests) {
        if (inputGuests != null && !inputGuests.trim().isEmpty()) {
            try {
                int guests = Integer.parseInt(inputGuests);
                if (guests < 1) {
                    throw new BadRequestException("Number of guests must be greater than 0");
                }
                return inputGuests;
            } catch (NumberFormatException e) {
                throw new BadRequestException("Number of guests must be a valid number");
            }
        }
        return fallbackGuests;
    }

    private String getValidatedSlotId(String timeFrom, String timeTo, String fallbackSlotId) {
        if (timeFrom == null || timeFrom.trim().isEmpty()) return fallbackSlotId;

        String slotId = findSlotIdByStartTime(timeFrom);

        if (timeTo != null && !timeTo.trim().isEmpty()) {
            String slotIdEnd = findSlotIdByEndTime(timeTo);
            if (!slotId.equals(slotIdEnd)) {
                throw new BadRequestException("Can Only Book For 90 minutes within given slot");
            }
        }

        return slotId;
    }



    private String getWaiterIfSlotChanged(Reservations booking, String newDate, String newSlotId, String locationId) {
        if (!newDate.equals(booking.getDate()) || !newSlotId.equals(booking.getSlotId())) {
            String waiterEmail = bookingRepository.findAvailableWaiterForSlot(locationId, newDate, newSlotId);
            if (waiterEmail == null) {
                throw new UnprocessableException("No waiters available for this location at the requested time");
            }
            return waiterEmail;
        }
        return booking.getWaiterEmail();
    }

    private CustomerBookingResponse buildCustomerBookingResponse(Reservations booking, String locationAddress, String slotId) {
        CustomerBookingResponse response = new CustomerBookingResponse();
        response.setId(booking.getReservationId());
        response.setStatus(booking.getStatus());
        response.setLocationAddress(locationAddress);
        response.setDate(booking.getDate());
        response.setTimeSlot(getTimeSlotString(slotId));
        response.setGuestsNumber(booking.getNumberOfGuests());
        return response;
    }





    //  HELPER METHODS
    private void validateBookingDate(String bookingDate) {
        try {
            // Parse the booking date
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate parsedBookingDate = LocalDate.parse(bookingDate, formatter);

            // Get current date
            LocalDate cr = LocalDate.now();
            LocalDate currentDate = cr.plusDays(1L);

            // Check if booking date is after current date
            if (parsedBookingDate.isBefore(currentDate)) {
                log.warn("Attempted to book for a past date: {}", bookingDate);
                throw new BadRequestException("Booking date cannot be in the past");
            }

            log.debug("Date validation passed for: {}", bookingDate);
        } catch (DateTimeParseException e) {
            log.error("Invalid date format: {}", bookingDate);
            throw new BadRequestException("Invalid date format. Please use yyyy-MM-dd format");
        }
    }

    private String findSlotIdByStartTime(String startTime) {
        String normalizedStartTime = normalizeTime(startTime);
        for (TimeSlot slot : timeSlots) {
            String slotStartTime = normalizeTime(slot.getStartTime());
            if (slotStartTime.equals(normalizedStartTime)) {
                return slot.getSlotId();
            }
        }
        throw new BadRequestException("Invalid start time");
    }

    private String findSlotIdByEndTime(String endTime) {
        String normalizedStartTime = normalizeTime(endTime);
        for (TimeSlot slot : timeSlots) {
            String slotEndTime = normalizeTime(slot.getEndTime());
            if (slotEndTime.equals(normalizedStartTime)) {
                return slot.getSlotId();
            }
        }
       throw new BadRequestException("Invalid end time");
    }

    private String normalizeTime(String time) {
        if (time.contains("a.m.") || time.contains("p.m.")) {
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
        return time;
    }

    private String getTimeSlotString(String slotId) {
        for (TimeSlot slot : timeSlots) {
            if (slot.getSlotId().equals(slotId)) {
                return slot.getStartTime() + " - " + slot.getEndTime();
            }
        }
        return "Unknown time slot";
    }

    /**
     * Generate a random secret code for feedback
     *
     * @return A 6-character alphanumeric code
     */
    private String generateSecretCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < 6; i++) {
            int index = ThreadLocalRandom.current().nextInt(chars.length());
            code.append(chars.charAt(index));
        }

        return code.toString();
    }


}
