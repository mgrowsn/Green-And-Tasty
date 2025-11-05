package com.epam.edp.demo.service_implementation;
import com.epam.edp.demo.dto.Slot;
import com.epam.edp.demo.dto.TimeSlot;
import com.epam.edp.demo.dto_response.AvailableTableDto;
import com.epam.edp.demo.dto_response.TableListResponse;
import com.epam.edp.demo.mapper.DiningMapper;
import com.epam.edp.demo.model.Dinings;
import com.epam.edp.demo.model.Locations;
import com.epam.edp.demo.model.Reservations;
import com.epam.edp.demo.repository.DiningRepository;
import com.epam.edp.demo.repository.RestaurantLocationRepository;
import com.epam.edp.demo.repository.TableAvailabilityRepository;
import com.epam.edp.demo.service.TableService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TableServiceImpl implements TableService {
    private static final Logger log = LoggerFactory.getLogger(TableServiceImpl.class);
    private static final Set<String> VALID_PARAMS = Set.of("locationId", "location_id", "date", "time", "timeslot", "guests");

    private final DiningRepository diningRepository;
    private final RestaurantLocationRepository restaurantLocationRepository;
    private final TableAvailabilityRepository tableAvailabilityRepository;
    private final DiningMapper diningMapper;

    // Use the Slot class to get time slot information
    private final Slot slot;

    // Maps for time slot lookups
    private final Map<String, String> slotIdToDisplay = new HashMap<>();
    private final Map<String, String> timeToSlotId = new HashMap<>();
    private final List<String> timeValues = new ArrayList<>();

    @Autowired
    public TableServiceImpl(
            DiningRepository diningRepository,
            RestaurantLocationRepository restaurantLocationRepository,
            TableAvailabilityRepository tableAvailabilityRepository,
            DiningMapper diningMapper) {
        this.diningRepository = diningRepository;
        this.restaurantLocationRepository = restaurantLocationRepository;
        this.tableAvailabilityRepository = tableAvailabilityRepository;
        this.diningMapper = diningMapper;

        // Initialize the Slot class
        this.slot = new Slot();

        // Initialize the time slot mappings
        initializeTimeSlotMappings();

        log.info("TableService initialized");
    }

    private void initializeTimeSlotMappings() {
        // Map slot IDs to display times and extract time values
        for (TimeSlot timeSlot : slot.getTimeSlotList()) {
            String slotId = timeSlot.getSlotId();
            String displayTime = timeSlot.getStartTime() + " - " + timeSlot.getEndTime();
            slotIdToDisplay.put(slotId, displayTime);

            // Extract hour from start time (e.g., "10:30 a.m." -> "10:30")
            String timeValue = extractTimeValue(timeSlot.getStartTime());
            if (timeValue != null) {
                timeValues.add(timeValue);
                timeToSlotId.put(timeValue, slotId);
            }
        }

        log.info("Time slot mappings initialized: {} entries", slotIdToDisplay.size());
    }

    private String extractTimeValue(String timeWithFormat) {
        // Extract just the hour and minute from formatted time strings like "10:30 a.m."
        try {
            String timePart = timeWithFormat.split(" ")[0]; // Get "10:30" from "10:30 a.m."

            // Handle special cases like "2:00 p.m." -> "14:00"
            if (timeWithFormat.toLowerCase().contains("p.m.") && !timeWithFormat.startsWith("12")) {
                String[] parts = timePart.split(":");
                int hour = Integer.parseInt(parts[0]) + 12;
                return String.format("%02d:%s", hour, parts[1]);
            }

            // Handle 12 a.m. case
            if (timeWithFormat.toLowerCase().contains("a.m.") && timeWithFormat.startsWith("12")) {
                String[] parts = timePart.split(":");
                return String.format("00:%s", parts[1]);
            }

            // For a.m. times, ensure proper format (e.g., "2:00 a.m." -> "02:00")
            if (timeWithFormat.toLowerCase().contains("a.m.")) {
                String[] parts = timePart.split(":");
                int hour = Integer.parseInt(parts[0]);
                return String.format("%02d:%s", hour, parts[1]);
            }

            return timePart;
        } catch (Exception e) {
            log.warn("Failed to extract time value from {}: {}", timeWithFormat, e.getMessage());
            return null;
        }
    }

    @Override
    public TableListResponse findAvailableTables(Map<String, String> queryParams) {
        try {
            log.info("Finding available tables with query params: {}", queryParams);

            // Validate query parameters
            validateQueryParameters(queryParams);

            // Extract and validate parameters
            QueryParameters params = extractQueryParameters(queryParams);

            // Get tables matching the criteria
            List<Dinings> dinings = fetchDiningTables(params.locationId);

            // Filter by capacity if guests parameter is provided
            dinings = filterTablesByCapacity(dinings, params.guests);

            // Get reservations for the date if specified
            List<Reservations> reservations = fetchReservations(params.date);

            // Get locations information
            Map<String, Locations> locationMap = fetchLocations();

            // Create response DTOs
            List<AvailableTableDto> tableDtos = createTableDtos(
                    dinings, locationMap, params.date, params.time, params.nearestSlotIds, reservations);

            TableListResponse response = new TableListResponse();
            response.setTables(tableDtos);
            return response;
        } catch (IllegalArgumentException e) {
            // For validation errors, log and rethrow as is
            log.warn("Invalid request parameter: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            // For other errors, add context and rethrow as a more specific exception
            log.error("Error finding available tables: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process table availability request: " + e.getMessage(), e);
        }
    }

    /**
     * Validates all query parameters
     */
    public void validateQueryParameters(Map<String, String> queryParams) {
        // Skip validation if no parameters
        if (queryParams == null || queryParams.isEmpty()) {
            return;
        }

        // Validate parameter names
        for (String param : queryParams.keySet()) {
            if (!VALID_PARAMS.contains(param)) {
                throw new IllegalArgumentException("Invalid query parameter: " + param);
            }
        }

        // Validate location ID if provided
        String locationId = getLocationId(queryParams);
        validateLocationId(locationId);

        // Validate date if provided
        String dateStr = queryParams.get("date");
        validateDate(dateStr);

        // Validate guests if provided
        String guestsStr = queryParams.get("guests");
        validateGuests(guestsStr);
    }

    /**
     * Validates location ID
     */
    private void validateLocationId(String locationId) {
        if (locationId == null || locationId.isEmpty()) {
            return;
        }

        // First validate format
        if (!locationId.matches("^\\d+$")) {
            throw new IllegalArgumentException("Invalid locationId format: must be a number");
        }

        // Then validate existence
        if (!isLocationExists(locationId)) {
            throw new IllegalArgumentException("Invalid locationId: Location not found");
        }
    }

    /**
     * Validates date
     */
    private void validateDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return;
        }

        try {
            LocalDate date = LocalDate.parse(dateStr);
            LocalDate today = LocalDate.now();

            // Check if date is in the past
            if (date.isBefore(today)) {
                throw new IllegalArgumentException("Invalid date: Cannot book tables for past dates");
            }

            // Check if date is more than 3 months in the future
            LocalDate maxDate = today.plusMonths(3);
            if (date.isAfter(maxDate)) {
                throw new IllegalArgumentException("Invalid date: Bookings are only available up to 3 months in advance");
            }
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Please use YYYY-MM-DD");
        }
    }

    /**
     * Validates guests
     */
    private void validateGuests(String guestsStr) {
        if (guestsStr == null || guestsStr.isEmpty()) {
            return;
        }

        try {
            int guests = Integer.parseInt(guestsStr);
            if (guests < 1) {
                throw new IllegalArgumentException("Guests must be at least 1");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid guests parameter: must be a number");
        }
    }

    private static class QueryParameters {
        String locationId;
        LocalDate date;
        LocalTime time;
        List<String> nearestSlotIds;
        Integer guests;
    }

    private QueryParameters extractQueryParameters(Map<String, String> queryParams) {
        QueryParameters params = new QueryParameters();

        if (queryParams == null) {
            return params;
        }

        // Extract locationId
        params.locationId = getLocationId(queryParams);

        // Extract date
        String dateStr = queryParams.get("date");
        if (dateStr != null && !dateStr.isEmpty()) {
            try {
                params.date = LocalDate.parse(dateStr);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid date format. Please use YYYY-MM-DD");
            }
        }

        // Extract time
        String timeStr = getTimeParam(queryParams);
        if (timeStr != null && !timeStr.isEmpty()) {
            try {
                params.time = LocalTime.parse(timeStr);
                params.nearestSlotIds = findNearestTimeSlots(params.time);
                log.info("Found nearest time slots: {}", params.nearestSlotIds);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid time format. Please use HH:MM");
            }
        }

        // Extract guests
        params.guests = getGuests(queryParams);

        return params;
    }

    private List<Dinings> fetchDiningTables(String locationId) {
        if (locationId != null && !locationId.isEmpty()) {
            return diningRepository.findByLocationId(locationId);
        } else {
            return diningRepository.findAll();
        }
    }

    private List<Dinings> filterTablesByCapacity(List<Dinings> dinings, Integer guests) {
        if (guests == null) {
            return dinings;
        }

        return dinings.stream()
                .filter(dining -> {
                    try {
                        int tableCapacity = Integer.parseInt(dining.getCapacity());
                        return tableCapacity >= guests;
                    } catch (NumberFormatException e) {
                        log.warn("Invalid capacity for table {}: {}", dining.getTableId(), dining.getCapacity());
                        return false;
                    }
                })
                .toList();
    }

    private List<Reservations> fetchReservations(LocalDate date) {
        if (date == null) {
            return new ArrayList<>();
        }

        try {
            List<Reservations> reservations = tableAvailabilityRepository.findByDate(date);
            log.info("Found {} reservations for date {}", reservations.size(), date);
            return reservations;
        } catch (Exception e) {
            log.error("Error fetching reservations for date {}: {}", date, e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    private Map<String, Locations> fetchLocations() {
        Map<String, Locations> locationMap = new HashMap<>();
        try {
            List<Locations> locations = restaurantLocationRepository.findAll();
            locations.forEach(location -> locationMap.put(location.getLocationId(), location));
            log.info("Found {} locations", locationMap.size());
        } catch (Exception e) {
            log.error("Error fetching locations: {}", e.getMessage(), e);
        }
        return locationMap;
    }

    private List<AvailableTableDto> createTableDtos(
            List<Dinings> dinings,
            Map<String, Locations> locationMap,
            LocalDate date,
            LocalTime time,
            List<String> nearestSlotIds,
            List<Reservations> reservations) {

        List<AvailableTableDto> tableDtos = new ArrayList<>();

        for (Dinings dining : dinings) {
            try {
                Locations location = locationMap.get(dining.getLocationId());
                if (location == null) {
                    log.warn("No location found for table {} with locationId {}",
                            dining.getTableId(), dining.getLocationId());
                    continue;
                }

                List<String> availableSlots = calculateAvailableTimeSlots(
                        dining, date, time, nearestSlotIds, reservations);

                if (!availableSlots.isEmpty()) {
                    AvailableTableDto dto = diningMapper.toAvailableTableDto(dining, location, availableSlots);
                    tableDtos.add(dto);
                }
            } catch (Exception e) {
                log.error("Error processing table {}: {}", dining.getTableId(), e.getMessage(), e);
                // Continue with next table
            }
        }

        return tableDtos;
    }

    @Override
    public boolean isLocationExists(String locationId) {
        try {
            return restaurantLocationRepository.existsById(locationId);
        } catch (Exception e) {
            log.error("Error checking location existence: {}", e.getMessage(), e);
            // If we can't check, assume it doesn't exist to be safe
            return false;
        }
    }

    /**
     * Extract locationId from query parameters
     */
    private String getLocationId(Map<String, String> queryParams) {
        if (queryParams == null) return null;

        if (queryParams.containsKey("locationId")) {
            return queryParams.get("locationId");
        } else if (queryParams.containsKey("location_id")) {
            return queryParams.get("location_id");
        }

        return null;
    }

    /**
     * Extract time parameter from query parameters
     */
    private String getTimeParam(Map<String, String> queryParams) {
        if (queryParams == null) return null;

        if (queryParams.containsKey("time")) {
            return queryParams.get("time");
        } else if (queryParams.containsKey("timeslot")) {
            return queryParams.get("timeslot");
        }

        return null;
    }

    /**
     * Extract and validate guests parameter
     */
    private Integer getGuests(Map<String, String> queryParams) {
        if (queryParams == null || !queryParams.containsKey("guests")) {
            return null;
        }

        String guestsStr = queryParams.get("guests");
        if (guestsStr == null || guestsStr.isEmpty()) {
            return null;
        }

        try {
            int guests = Integer.parseInt(guestsStr);
            if (guests < 1) {
                throw new IllegalArgumentException("Guests must be at least 1");
            }
            return guests;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid guests parameter: must be a number");
        }
    }

    /**
     * Find the nearest 2 time slots to the requested time
     */
    private List<String> findNearestTimeSlots(LocalTime requestedTime) {
        try {
            return findNearestTimeSlotsInternal(requestedTime);
        } catch (Exception e) {
            log.error("Error finding nearest time slots: {}", e.getMessage(), e);
            return getDefaultTimeSlots();
        }
    }

    private List<String> findNearestTimeSlotsInternal(LocalTime requestedTime) {
        // Format the requested time to HH:mm
        String requestedTimeStr = requestedTime.format(DateTimeFormatter.ofPattern("HH:mm"));

        // Check if the requested time exactly matches one of our slots
        if (timeToSlotId.containsKey(requestedTimeStr)) {
            String slotId = timeToSlotId.get(requestedTimeStr);
            return Collections.singletonList(slotId);
        }

        // Find the 2 nearest time slots
        List<String> result = new ArrayList<>(2);
        TreeMap<Long, String> distanceMap = new TreeMap<>();

        for (String timeValue : timeValues) {
            LocalTime slotLocalTime = LocalTime.parse(timeValue);
            long distance = Math.abs(slotLocalTime.toSecondOfDay() - requestedTime.toSecondOfDay());
            distanceMap.put(distance, timeValue);
        }

        // Get the 2 closest slots
        int count = 0;
        for (String timeValue : distanceMap.values()) {
            String slotId = timeToSlotId.get(timeValue);
            if (slotId != null) {
                result.add(slotId);
                count++;
                if (count == 2) break;
            }
        }

        return result;
    }

    private List<String> getDefaultTimeSlots() {
        List<String> defaultSlots = new ArrayList<>();
        if (!slot.getTimeSlotList().isEmpty()) {
            defaultSlots.add(slot.getTimeSlotList().get(0).getSlotId());
            if (slot.getTimeSlotList().size() > 1) {
                defaultSlots.add(slot.getTimeSlotList().get(1).getSlotId());
            }
        }
        return defaultSlots;
    }

    private List<String> calculateAvailableTimeSlots(
            Dinings dining,
            LocalDate date,
            LocalTime requestedTime,
            List<String> nearestSlotIds,
            List<Reservations> reservations) {

        try {
            return calculateAvailableTimeSlotsInternal(dining, date, requestedTime, nearestSlotIds, reservations);
        } catch (Exception e) {
            log.error("Error calculating available time slots: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    private List<String> calculateAvailableTimeSlotsInternal(
            Dinings dining,
            LocalDate date,
            LocalTime requestedTime,
            List<String> nearestSlotIds,
            List<Reservations> reservations) {

        // If no date is specified, return all time slots as available
        if (date == null) {
            return handleNoDateSpecified(requestedTime, nearestSlotIds);
        }

        // Start with all slot IDs
        List<String> availableSlotIds = slot.getTimeSlotList().stream()
                .map(TimeSlot::getSlotId)
                .collect(Collectors.toList());

        // Filter reservations for this specific table on the given date
        List<Reservations> tableReservations = filterReservationsForTable(dining, reservations);

        // Check each reservation and remove corresponding time slots
        for (Reservations reservation : tableReservations) {
            String slotId = reservation.getSlotId();
            if (slotId != null && !slotId.isEmpty()) {
                availableSlotIds.remove(slotId);
            }
        }

        // If a specific time is requested, filter to show only the nearest time slots
        if (requestedTime != null && nearestSlotIds != null) {
            return filterForRequestedTime(availableSlotIds, nearestSlotIds);
        }

        // Convert all available slot IDs to their display formats
        return availableSlotIds.stream()
                .map(slotIdToDisplay::get)
                .filter(Objects::nonNull)
                .toList();
    }

    private List<String> handleNoDateSpecified(LocalTime requestedTime, List<String> nearestSlotIds) {
        if (requestedTime != null && nearestSlotIds != null) {
            // If only time is specified (no date), return only the nearest time slots
            List<String> formattedSlots = new ArrayList<>();
            for (String slotId : nearestSlotIds) {
                String formattedSlot = slotIdToDisplay.get(slotId);
                if (formattedSlot != null) {
                    formattedSlots.add(formattedSlot);
                }
            }
            return formattedSlots;
        }
        // If no time and no date, return all formatted slots
        return slot.getTimeSlotList().stream()
                .map(timeSlot -> timeSlot.getStartTime() + " - " + timeSlot.getEndTime())
                .toList();
    }

    private List<Reservations> filterReservationsForTable(Dinings dining, List<Reservations> reservations) {
        return reservations.stream()
                .filter(reservation -> {
                    // Only consider active reservations (not cancelled)
                    if (reservation.getStatus() != null &&
                            reservation.getStatus().equalsIgnoreCase("Cancelled")) {
                        return false;
                    }

                    // Check if this reservation is for the current table
                    return reservation.getTableId() != null &&
                            reservation.getTableId().equals(dining.getTableId());
                })
                .toList();
    }

    private List<String> filterForRequestedTime(List<String> availableSlotIds, List<String> nearestSlotIds) {
        // Filter to keep only the nearest time slots that are available
        List<String> availableNearestSlots = availableSlotIds.stream()
                .filter(nearestSlotIds::contains)
                .toList();

        // If none of the nearest slots are available, return empty list
        if (availableNearestSlots.isEmpty()) {
            return Collections.emptyList();
        }

        // Convert the available nearest slots to their formatted display versions
        return availableNearestSlots.stream()
                .map(slotIdToDisplay::get)
                .filter(Objects::nonNull)
                .toList();
    }
}