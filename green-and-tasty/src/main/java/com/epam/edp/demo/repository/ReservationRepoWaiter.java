package com.epam.edp.demo.repository;
import com.epam.edp.demo.model.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.*;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class ReservationRepoWaiter {

    private static final Logger LOG = LoggerFactory.getLogger(ReservationRepoWaiter.class);

    private final DynamoDbEnhancedClient enhancedClient;


    @Value("${Reservations-Table}")
    private String bookingWaiterTable;

    @Value("${Locations-Table}")
    private String locationsTable;

    @Value("${Dinings-Table}")
    private String tableInfoTable;

    @Value("${Orders-Table}")
    private String orderTable;

    @Value("${Waiters-Table}")
    private String waiterTable;

    @Value("${Users-Table}")
    private String usersTable;

    public BookingWaiter createBooking(BookingWaiter booking) {
        try {
            DynamoDbTable<Reservations> table = enhancedClient.table(bookingWaiterTable,
                    TableSchema.fromBean(Reservations.class));
                    table.putItem(mapToReservation(booking));
            return booking;
        } catch (Exception e) {
            LOG.error("Failed to create booking: {}", e.getMessage());
            throw e;
        }
    }
    public Reservations mapToReservation(BookingWaiter item) {
        return new Reservations(
                item.getReservationId(),
                item.getCustomerEmail(),
                item.getDate(),
                item.getLocationId(),
                item.getNumberOfGuests(),
                "","",
                item.getSlotId(),
                item.getStatus(),
                item.getTableId(),
                item.getWaiterEmail()
        );
    }


    public boolean isTableAlreadyBooked(String locationId, String tableId, String date, String slotId) {
        DynamoDbTable<Reservations> table = enhancedClient.table(bookingWaiterTable,
                TableSchema.fromBean(Reservations.class));

        Map<String, String> expressionNames = new HashMap<>();
        expressionNames.put("#date", "date");

        Map<String, AttributeValue> expressionValues = new HashMap<>();
        expressionValues.put(":locationId", AttributeValue.builder().s(locationId).build());
        expressionValues.put(":tableId", AttributeValue.builder().s(tableId).build());
        expressionValues.put(":date", AttributeValue.builder().s(date).build());
        expressionValues.put(":slotId", AttributeValue.builder().s(slotId).build());

        Expression expression = Expression.builder()
                .expression("locationId = :locationId and tableId = :tableId and #date = :date and slotId = :slotId")
                .expressionNames(expressionNames)
                .expressionValues(expressionValues)
                .build();

        return table.scan(r -> r.filterExpression(expression))
                .items()
                .iterator()
                .hasNext();
    }

    

    public String getTableId(String locationId, String tableNumber) {

        DynamoDbTable<Dinings> table = enhancedClient.table(tableInfoTable,
                TableSchema.fromBean(Dinings.class));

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

    public String getLocationAddress(String locationId) {
        System.out.println(locationId+ "loc id");
        DynamoDbTable<Locations> table = enhancedClient.table(locationsTable,
                TableSchema.fromBean(Locations.class));
        Locations loc = table.getItem(r -> r.key(k -> k.partitionValue(locationId)));
        return loc != null ? loc.getAddress() : "Unknown Location";
    }

    public String findLocationIdFromWaiterTable(String waiterEmail) {
        DynamoDbTable<Waiters> table = enhancedClient.table(waiterTable,
                TableSchema.fromBean(Waiters.class));
        Waiters loc = table.getItem(r -> r.key(k -> k.partitionValue(waiterEmail)));
        return waiterEmail.contains("@") ? loc.getLocationId(): null;
    }

    public String findUserNameFromEmail(String email) {
        DynamoDbTable<Users> users = enhancedClient.table(usersTable,
                TableSchema.fromBean(Users.class));

        Map<String, AttributeValue> expressionValues = new HashMap<>();
        expressionValues.put(":e", AttributeValue.builder().s(email).build());

        Expression expression = Expression.builder()
                .expression("email = :e")
                .expressionValues(expressionValues)
                .build();

        return users.scan(r -> r.filterExpression(expression))
                .items()
                .stream()
                .findFirst()
                .map(Users::getUsername)
                .orElse("Unknown User");
    }


    public String findNumberOfDishesOfOrder(String customerEmail) {
        DynamoDbTable<Orders> table = enhancedClient.table(orderTable, TableSchema.fromBean(Orders.class));

        Expression filterExpression = Expression.builder()
                .expression("customerEmail = :customerEmail")
                .putExpressionValue(":customerEmail", AttributeValue.builder().s(customerEmail).build())
                .build();

        List<Orders> orders = table.scan(r -> r.filterExpression(filterExpression))
                .items()
                .stream()
                .collect(Collectors.toList());

        if (orders.isEmpty()) {
            throw new IllegalArgumentException("No orders found for customer email: " + customerEmail);
        }

        Orders order = orders.get(0);
        if (order.getDishItems() == null) {
            throw new RuntimeException("Reservation data incomplete: not found");
        }
        return String.valueOf(order.getDishItems().size());
    }

    public String updateBooking(String customerEmail, String slotId, String tableId, String date) {
        try {
            DynamoDbTable<Reservations> table = enhancedClient.table(bookingWaiterTable, TableSchema.fromBean(Reservations.class));

            Map<String, AttributeValue> expressionValues = new HashMap<>();
            expressionValues.put(":ce", AttributeValue.builder().s(customerEmail).build());
            expressionValues.put(":d", AttributeValue.builder().s(date).build());

            Map<String, String> expressionNames = new HashMap<>();
            expressionNames.put("#d", "date");

            Expression expression = Expression.builder()
                    .expression("customerEmail = :ce and #d = :d")
                    .expressionValues(expressionValues)
                    .expressionNames(expressionNames)
                    .build();

            List<Reservations> bookings = table.scan(r -> r.filterExpression(expression))
                    .items()
                    .stream()
                    .collect(Collectors.toList());

            if (bookings.isEmpty()) {
                return "No Reservation Found";
            }

            Reservations booking = bookings.get(0);
            booking.setSlotId(slotId);
            booking.setTableId(tableId);
            table.putItem(booking);

            return "Reservation Updated";
        } catch (Exception e) {
            LOG.error("Failed to update reservation: {}", e.getMessage(), e);
            return "Failed to update reservation";
        }
    }

    public boolean checkReservationExists(String reservationId, String waiterEmail) {
        try {
            DynamoDbTable<Reservations> table = enhancedClient.table(bookingWaiterTable, TableSchema.fromBean(Reservations.class));
            Key key = Key.builder().partitionValue(reservationId).build();
            Reservations reservation = table.getItem(r -> r.key(key));
            return reservation != null && waiterEmail.equals(reservation.getWaiterEmail());
        } catch (Exception e) {
            LOG.error("Failed to check reservation existence: {}", e.getMessage(), e);
            throw e;
        }
    }
    public boolean findWaiterExistORNot(String email)
    {
        DynamoDbTable<Waiters> usersDynamoDbTable = enhancedClient
                .table(waiterTable, TableSchema.fromBean(Waiters.class));
        Key key = Key.builder()
                .partitionValue(email)
                .build();
        Waiters item = usersDynamoDbTable.getItem(key);
        return Optional.ofNullable(item).isPresent();
    }
    public boolean deleteReservationById(String reservationId) {
        try {
            DynamoDbTable<Reservations> table = enhancedClient.table(bookingWaiterTable, TableSchema.fromBean(Reservations.class));
            Key key = Key.builder().partitionValue(reservationId).build();
            table.deleteItem(r -> r.key(key));
            LOG.info("Reservation with ID {} deleted successfully.", reservationId);
            return true;
        } catch (Exception e) {
            LOG.error("Failed to delete reservation: {}", e.getMessage(), e);
            throw e;
        }
    }
}
