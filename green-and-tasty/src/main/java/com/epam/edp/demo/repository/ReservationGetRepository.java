package com.epam.edp.demo.repository;

import com.epam.edp.demo.dto.TimeSlot;
import com.epam.edp.demo.dto_request.ReservationGet;
import com.epam.edp.demo.model.*;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.core.waiters.Waiter;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class ReservationGetRepository {
    private static final Logger LOG = LoggerFactory.getLogger(ReservationGetRepository.class);

    private final DynamoDbEnhancedClient enhancedClient;

    @Value("${Reservations-Table}")
    private String reservationTableName;

    @Value("${Locations-Table}")
    private String locationTableName;

    @Value("${Waiters-Table}")
    private String waiterTable;

    @Value("${Dinings-Table}")
    private String tableInfoTable;

    @Value("${Orders-Table}")
    private String orderTable;

    @Value("${Users-Table}")
    private String userTable;

    private final Map<String, TimeSlot> slotMap;

    public ReservationGetRepository(DynamoDbClient dynamoDbClient) {
        this.enhancedClient = DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();
        this.slotMap = initializeSlotMap();
    }

    @PostConstruct
    public void init() {
        LOG.info("Initialized ReservationRepository with tables:");
        LOG.info("Reservation table: {}", reservationTableName);
        LOG.info("Location table: {}", locationTableName);
        LOG.info("Initialized slot map with {} entries", slotMap.size());
    }

    private Map<String, TimeSlot> initializeSlotMap() {
        Map<String, TimeSlot> map = new HashMap<>();
        addSlot(map, "1", "10:30 a.m.", "12:00 p.m");
        addSlot(map, "2", "12:15 p.m.", "1:45 p.m");
        addSlot(map, "3", "2:00 p.m.", "3:30 p.m");
        addSlot(map, "4", "3:45 p.m.", "5:15 p.m");
        addSlot(map, "5", "5:30 p.m.", "7:00 p.m");
        addSlot(map, "6", "7:15 p.m.", "8:45 p.m");
        addSlot(map, "7", "9:00 p.m.", "10:30 p.m");
        return map;
    }

    private void addSlot(Map<String, TimeSlot> map, String slotId, String startTime, String endTime) {
        TimeSlot slot = new TimeSlot();
        slot.setSlotId(slotId);
        slot.setStartTime(startTime);
        slot.setEndTime(endTime);
        map.put(slotId, slot);
    }

    public String findUserNameFromEmail(String customerEmail) {
        DynamoDbTable<Users> users = enhancedClient.table(userTable, TableSchema.fromBean(Users.class));

        Expression expression = Expression.builder()
                .expression("email = :email")
                .expressionValues(Map.of(":email", AttributeValue.fromS(customerEmail)))
                .build();

        return users.scan(ScanEnhancedRequest.builder().filterExpression(expression).build())
                .items()
                .stream()
                .findFirst()
                .map(user -> user.getFirstName() + " " + Optional.ofNullable(user.getLastName()).orElse(""))
                .orElse("Unknown User");
    }



    public String getTableNumber(String locationId, String tableId) {

        DynamoDbTable<Dinings> table = enhancedClient.table(tableInfoTable, TableSchema.fromBean(Dinings.class));

        Expression filterExpression = Expression.builder()
                .expression("locationId = :locationId AND tableId = :tableId")
                .putExpressionValue(":locationId", AttributeValue.builder().s(locationId).build())
                .putExpressionValue(":tableId", AttributeValue.builder().s(tableId).build())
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
        return tableItem.getTableNumber();
    }

    public List<Reservations> findReservationsByEmail(String email) {
        try {
            DynamoDbTable<Reservations> reservations = enhancedClient.table(
                    reservationTableName,
                    TableSchema.fromBean(Reservations.class)
            );

            Expression expression = Expression.builder()
                    .expression("waiterEmail = :email")
                    .expressionValues(Map.of(":email", AttributeValue.fromS(email)))
                    .build();

            return reservations.scan(ScanEnhancedRequest.builder().filterExpression(expression).build())
                    .items()
                    .stream()
                    .collect(Collectors.toList());

        } catch (Exception e) {
            LOG.error("Error finding reservations by email: {}", e.getMessage(), e);
            throw new IllegalArgumentException("Error finding reservations by email: " + e.getMessage(), e);
        }
    }


    public TimeSlot getSlotById(String slotId) {
        return slotMap.get(slotId);
    }

    public String findNumberOfDishesOfOrder(String customerEmail) {
        DynamoDbTable<Orders> orders = enhancedClient.table(orderTable, TableSchema.fromBean(Orders.class));

        Expression expression = Expression.builder()
                .expression("customerEmail = :email")
                .expressionValues(Map.of(":email", AttributeValue.fromS(customerEmail)))
                .build();

        return orders.scan(ScanEnhancedRequest.builder().filterExpression(expression).build())
                .items()
                .stream()
                .findFirst()
                .map(order -> String.valueOf(order.getDishItems().size()))
                .orElse("0");
    }

    public String findLocationIdFromWaiterTable(String waiterEmail) {
        DynamoDbTable<Waiters> waiters = enhancedClient.table(waiterTable, TableSchema.fromBean(Waiters.class));

        Expression expression = Expression.builder()
                .expression("email = :email")
                .expressionValues(Map.of(":email", AttributeValue.fromS(waiterEmail)))
                .build();

        return waiters.scan(ScanEnhancedRequest.builder().filterExpression(expression).build())
                .items()
                .stream()
                .findFirst()
                .map(Waiters::getLocationId)
                .orElseThrow(() -> new RuntimeException("Waiter not found with email: " + waiterEmail));
    }


    public String getLocationAddress(String locationId) {
        try {
            DynamoDbTable<Locations> locations = enhancedClient.table(locationTableName,
                    TableSchema.fromBean(Locations.class));
            Key key = Key.builder().partitionValue(locationId).build();
            Locations item = locations.getItem(r -> r.key(key));
            return item != null ? item.getAddress() : "Unknown Location";
        } catch (Exception e) {
            LOG.error("Error fetching location address for locationId {}: {}", locationId, e.getMessage(), e);
            throw new IllegalArgumentException("Unknown Location", e);
        }
    }

}