package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.Dinings;
import com.epam.edp.demo.model.Locations;
import com.epam.edp.demo.model.Reservations;
import com.epam.edp.demo.model.Waiters;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.*;

@Repository
@RequiredArgsConstructor
public class CustomerReservationRepository {
    @Value("${Reservations-Table}")
    private String reservationsTable;
    @Value("${Locations-Table}")
    private String locationTable;
    @Value("${Dinings-Table}")
    private String diningTable;
    @Value("${Waiters-Table}")
    private String waitersTable;

    private final DynamoDbEnhancedClient enhancedClient;
    private static final int MAX_TABLES_PER_WAITER = 4;
    private static final Logger log = LoggerFactory.getLogger(CustomerReservationRepository.class);
    
    

    public boolean isTableValidForLocation(String locationId, String tableNumber) {
        DynamoDbTable<Dinings> table = enhancedClient.table(diningTable, TableSchema.fromBean(Dinings.class));

        Expression filterExpression = Expression.builder()
                .expression("locationId = :locationId AND tableNumber = :tableNumber")
                .putExpressionValue(":locationId", AttributeValue.builder().s(locationId).build())
                .putExpressionValue(":tableNumber", AttributeValue.builder().s(tableNumber).build())
                .build();

        ScanEnhancedRequest request = ScanEnhancedRequest.builder()
                .filterExpression(filterExpression)
                .build();

        PageIterable<Dinings> results = table.scan(request);

        return results.stream().iterator().hasNext();
    }

    public boolean hasTableSufficientCapacity(String locationId, String tableNumber, String numberOfGuests) {
        if (!isTableValidForLocation(locationId, tableNumber)) {
            return false;
        }

        // Get the table capacity
        int capacity = getTableCapacity(locationId, tableNumber);
        if (capacity == -1) {
            return false;
        }

        // Check if the capacity is sufficient
        int guests = Integer.parseInt(numberOfGuests);
        return capacity >= guests;


    }

    private int getTableCapacity(String locationId, String tableNumber) {
        DynamoDbTable<Dinings> table = enhancedClient.table(diningTable, TableSchema.fromBean(Dinings.class));

        Expression filterExpression = Expression.builder()
                .expression("locationId = :locationId AND tableNumber = :tableNumber")
                .putExpressionValue(":locationId", AttributeValue.builder().s(locationId).build())
                .putExpressionValue(":tableNumber", AttributeValue.builder().s(tableNumber).build())
                .build();

        ScanEnhancedRequest request = ScanEnhancedRequest.builder()
                .filterExpression(filterExpression)
                .build();

        PageIterable<Dinings> results = table.scan(request);
        Optional<Dinings> matchedTable = results.items().stream().findFirst();
        if (matchedTable.isEmpty()) {
            return -1;
        }

        Dinings tableItem = matchedTable.get();
        if (tableItem.getCapacity() == null) {
            return -1;
        }
        try {
            return Integer.parseInt(tableItem.getCapacity());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public String getTableId(String locationId, String tableNumber) {

        DynamoDbTable<Dinings> table = enhancedClient.table(diningTable, TableSchema.fromBean(Dinings.class));

        Expression filterExpression = Expression.builder()
                .expression("locationId = :locationId AND tableNumber = :tableNumber")
                .putExpressionValue(":locationId", AttributeValue.builder().s(locationId).build())
                .putExpressionValue(":tableNumber", AttributeValue.builder().s(tableNumber).build())
                .build();

        ScanEnhancedRequest request = ScanEnhancedRequest.builder()
                .filterExpression(filterExpression)
                .build();

        PageIterable<Dinings> results = table.scan(request);

        Optional<Dinings> matchedTable = results.items().stream().findFirst();

        if (matchedTable.isEmpty()) {
            return null;
        }
        Dinings tableItem = matchedTable.get();

        if (tableItem.getTableId() == null) {
            return null;
        }
        return tableItem.getTableId();
    }


    public boolean isTableAlreadyBooked(String locationId, String tableId, String date, String slotId) {

        DynamoDbTable<Reservations> table = enhancedClient.table(reservationsTable, TableSchema.fromBean(Reservations.class));

        Map<String, String> expressionAttributeNames = new HashMap<>();
        expressionAttributeNames.put("#date", "date");
        expressionAttributeNames.put("#status", "status");

        Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        expressionAttributeValues.put(":locationId", AttributeValue.builder().s(locationId).build());
        expressionAttributeValues.put(":tableId", AttributeValue.builder().s(tableId).build());
        expressionAttributeValues.put(":date", AttributeValue.builder().s(date).build());
        expressionAttributeValues.put(":slotId", AttributeValue.builder().s(slotId).build());
        expressionAttributeValues.put(":status", AttributeValue.builder().s("Reserved").build());

        Expression expression = Expression.builder()
                .expression("locationId = :locationId AND tableId = :tableId AND #date = :date AND slotId = :slotId AND #status = :status")
                .expressionNames(expressionAttributeNames)
                .expressionValues(expressionAttributeValues)
                .build();

        // Perform scan with filter
        ScanEnhancedRequest request = ScanEnhancedRequest.builder()
                .filterExpression(expression)
                .build();

        PageIterable<Reservations> results = table.scan(request);
        return results.items().iterator().hasNext();
    }

    public String getLocationAddress(String locationId) {
        DynamoDbTable<Locations> table = enhancedClient.table(locationTable, TableSchema.fromBean(Locations.class));

        Locations key = new Locations();
        key.setLocationId(locationId);

        Locations location = table.getItem(r -> r.key(Key.builder()
                .partitionValue(locationId)
                .build()));

        if (location == null) {
            return "Unknown Location";
        }

        return location.getAddress();
    }

    public boolean isLocationExist(String locationId) {
        DynamoDbTable<Locations> table = enhancedClient.table(locationTable, TableSchema.fromBean(Locations.class));

        Locations location = table.getItem(r -> r.key(Key.builder()
                .partitionValue(locationId)
                .build()));

        return location != null;
    }

    public String findAvailableWaiterForSlot(String locationId, String date, String slotId) {
        
        List<String> waiters = getWaiterEmailsByLocation(locationId); // Must use enhanced client internally

        if (waiters.isEmpty()) {
            return null;
        }

        Map<String, Integer> availableWaiterBookingCounts = new HashMap<>();

        for (String waiterEmail : waiters) {
            if (hasWaiterReachedMaxTables(waiterEmail, date, slotId)) {
                continue;
            }

            int bookingCount = countWaiterBookingsForDate(waiterEmail, date);
            availableWaiterBookingCounts.put(waiterEmail, bookingCount);
        }

        if (availableWaiterBookingCounts.isEmpty()) {
            return null;
        }

        return availableWaiterBookingCounts.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    private List<String> getWaiterEmailsByLocation(String locationId) {
        log.info("Getting waiters for location: {}", locationId);

        // Reference to the enhanced DynamoDB table
        DynamoDbTable<Waiters> waiterTable = enhancedClient.table(waitersTable, TableSchema.fromBean(Waiters.class));

        // Create the query filter
        Expression filterExpression = Expression.builder()
                .expression("locationId = :locationId")
                .expressionValues(Map.of(":locationId", AttributeValue.builder().s(locationId).build()))
                .build();

        // Scan with filter
        PageIterable<Waiters> results = waiterTable.scan(r -> r.filterExpression(filterExpression));

        List<String> waiterEmails = new ArrayList<>();
        results.stream()
                .flatMap(page -> page.items().stream())
                .map(Waiters::getEmail)
                .forEach(waiterEmails::add);

        log.info("Found {} waiters for location {}", waiterEmails.size(), locationId);
        return waiterEmails;
    }

    private int countWaiterBookingsForDate(String waiterEmail, String date) {
        
        Expression filterExpression = Expression.builder()
                .expression("waiterEmail = :waiterEmail AND #date = :date AND #status = :status")
                .expressionValues(Map.of(
                        ":waiterEmail", AttributeValue.fromS(waiterEmail),
                        ":date", AttributeValue.fromS(date),
                        ":status", AttributeValue.fromS("Reserved")
                ))
                .expressionNames(Map.of(
                        "#date", "date",     // 'date' is a reserved word in DynamoDB
                        "#status", "status"
                ))
                .build();

        // Get the enhanced table reference
        DynamoDbTable<Reservations> bookingTable = enhancedClient.table(reservationsTable, TableSchema.fromBean(Reservations.class));

        // Perform the scan with the filter
        PageIterable<Reservations> results = bookingTable.scan(r -> r.filterExpression(filterExpression));

        // Count the number of matching bookings
        return results.items().stream().mapToInt(b -> 1).sum();
    }

    private boolean hasWaiterReachedMaxTables(String waiterEmail, String date, String slotId) {
        int tableCount = countWaiterTablesForSlot(waiterEmail, date, slotId);
        boolean hasReachedMax = tableCount >= MAX_TABLES_PER_WAITER;

        log.info("Waiter {} has {} tables assigned for date {} and slot {}. Max reached: {}",
                waiterEmail, tableCount, date, slotId, hasReachedMax);

        return hasReachedMax;
    }

    private int countWaiterTablesForSlot(String waiterEmail, String date, String slotId) {

        Expression filterExpression = Expression.builder()
                .expression("waiterEmail = :waiterEmail AND #date = :date AND slotId = :slotId AND #status = :status")
                .expressionValues(Map.of(
                        ":waiterEmail", AttributeValue.fromS(waiterEmail),
                        ":date", AttributeValue.fromS(date),
                        ":slotId", AttributeValue.fromS(slotId),
                        ":status", AttributeValue.fromS("Reserved")
                ))
                .expressionNames(Map.of(
                        "#date", "date",     // 'date' is a reserved keyword
                        "#status", "status"
                ))
                .build();

        // Get the table reference
        DynamoDbTable<Reservations> bookingTable = enhancedClient.table(reservationsTable, TableSchema.fromBean(Reservations.class));

        // Perform the scan with filter
        PageIterable<Reservations> results = bookingTable.scan(r -> r.filterExpression(filterExpression));

        // Count the results
        return results.items().stream().mapToInt(b -> 1).sum();
    }
    public Reservations getBookingById(String reservationId) {
        DynamoDbTable<Reservations> bookingTable = enhancedClient.table(reservationsTable, TableSchema.fromBean(Reservations.class));

        Reservations booking = bookingTable.getItem(r -> r.key(k -> k.partitionValue(reservationId)));

        if (booking == null) {
            log.warn("Booking not found with ID: {}", reservationId);
            return null;
        }

        log.info("Found booking with ID: {}", reservationId);
        return booking;
    }
    public String getTableNumber(String locationId, String tableId) {
            DynamoDbTable<Dinings> table = enhancedClient.table(diningTable, TableSchema.fromBean(Dinings.class));

            Expression filterExpression = Expression.builder()
                    .expression("locationId = :locationId AND tableId = :tableId")
                    .expressionValues(Map.of(
                            ":locationId", AttributeValue.builder().s(locationId).build(),
                            ":tableId", AttributeValue.builder().s(tableId).build()
                    ))
                    .build();

            PageIterable<Dinings> pages = table.scan(r -> r.filterExpression(filterExpression));

            Optional<Dinings> match = pages.items().stream().findFirst();

            if (match.isEmpty()) {
                log.warn("Table with ID {} not found at location {}", tableId, locationId);
                return null;
            }

            return match.get().getTableNumber();
    }

    public boolean isTableAlreadyBookedExcludingCurrent(String locationId, String tableId, String date, String slotId, String currentReservationId) {

            // Reference to the enhanced client table
            DynamoDbTable<Reservations> table = enhancedClient.table(reservationsTable, TableSchema.fromBean(Reservations.class));

            // Filter expression with attribute values
            Expression filterExpression = Expression.builder()
                    .expression("locationId = :locationId AND tableId = :tableId AND #date = :date AND slotId = :slotId AND #status = :status AND reservationId <> :reservationId")
                    .expressionNames(Map.of(
                            "#date", "date",
                            "#status", "status"
                    ))
                    .expressionValues(Map.of(
                            ":locationId", AttributeValue.builder().s(locationId).build(),
                            ":tableId", AttributeValue.builder().s(tableId).build(),
                            ":date", AttributeValue.builder().s(date).build(),
                            ":slotId", AttributeValue.builder().s(slotId).build(),
                            ":status", AttributeValue.builder().s("Reserved").build(),
                            ":reservationId", AttributeValue.builder().s(currentReservationId).build()
                    ))
                    .build();

            // Scan with the filter
            PageIterable<Reservations> pages = table.scan(r -> r.filterExpression(filterExpression));

            return pages.items().iterator().hasNext();
    }




    // MAIN METHODS
    public Reservations createBooking(Reservations booking) {
        DynamoDbTable<Reservations> bookingTable = enhancedClient.table(reservationsTable, TableSchema.fromBean(Reservations.class));

        // Put the booking item directly
        bookingTable.putItem(booking);
        log.info("Booking created successfully: {}", booking.getReservationId());
        return booking;
    }

    public Reservations updateBooking(Reservations booking) {
            DynamoDbTable<Reservations> table = enhancedClient.table(reservationsTable, TableSchema.fromBean(Reservations.class));

            table.putItem(booking);
            log.info("Booking updated successfully: {}", booking.getReservationId());
            return booking;
    }
}
