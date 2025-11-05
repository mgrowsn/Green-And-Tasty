package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.Locations;
import com.epam.edp.demo.model.Reservations;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.UpdateItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class GetReservationRepository {
    private static final Logger log = LoggerFactory.getLogger(GetReservationRepository.class);

    @Value("${Reservations-Table}")
    private String reservationTableName;

    @Value("${Locations-Table}")
    private String locationTableName;


    private final DynamoDbEnhancedClient enhancedClient;

    public List<Reservations> findReservationsByEmail(String email) {
        try {
            log.info("Finding reservations for email: {}", email);

            // Create a DynamoDB table object
            DynamoDbTable<Reservations> reservationTable = enhancedClient.table(
                    reservationTableName,
                    TableSchema.fromBean(Reservations.class));

            // Create expression attributes for the filter
            Map<String, AttributeValue> expressionValues = new HashMap<>();
            expressionValues.put(":emailValue", AttributeValue.builder().s(email).build());

            // Create filter expression
            Expression filterExpression = Expression.builder()
                    .expression("customerEmail = :emailValue")
                    .expressionValues(expressionValues)
                    .build();

            // Create scan request with filter
            ScanEnhancedRequest scanRequest = ScanEnhancedRequest.builder()
                    .filterExpression(filterExpression)
                    .build();

            // Execute the scan
            PageIterable<Reservations> pagedResults = reservationTable.scan(scanRequest);

            // Collect results
            List<Reservations> reservations = new ArrayList<>();
            pagedResults.items().forEach(reservations::add);

            log.warn("Found {} reservations for user: {}", reservations.size(), email);
            return reservations;
        } catch (Exception e) {
            log.error("Error finding reservations by email: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding reservations by email: " + e.getMessage(), e);
        }
    }

    public Locations getLocationById(String locationId) {
        try {
            log.info("Getting location by ID: {}", locationId);

            DynamoDbTable<Locations> locationTable = enhancedClient.table(
                    locationTableName,
                    TableSchema.fromBean(Locations.class));

            Key key = Key.builder().partitionValue(locationId).build();

            Locations location = locationTable.getItem(key);

            if (location == null) {
                log.warn("Location not found: {}", locationId);
                return null;
            }

            log.info("Found location: {}", location.getLocationId());
            return location;
        } catch (Exception e) {
            log.error("Error getting location by ID: {}", locationId, e);
            return null;
        }
    }

    /**
     * Updates the status of a reservation in the database
     * @param reservationId The ID of the reservation to update
     * @param newStatus The new status to set
     * @return true if update was successful, false otherwise
     */
    public boolean updateReservationStatus(String reservationId, String newStatus) {
        try {
            log.info("Updating reservation {} status to {}", reservationId, newStatus);

            DynamoDbTable<Reservations> reservationTable = enhancedClient.table(
                    reservationTableName,
                    TableSchema.fromBean(Reservations.class));

            Key key = Key.builder().partitionValue(reservationId).build();
            Reservations reservation = reservationTable.getItem(key);

            if (reservation == null) {
                log.warn("Reservation not found for status update: {}", reservationId);
                return false;
            }

            reservation.setStatus(newStatus);

            reservationTable.updateItem(reservation);

            log.info("Successfully updated reservation {} status to {}", reservationId, newStatus);
            return true;
        } catch (Exception e) {
            log.error("Error updating reservation status: {}", e.getMessage(), e);
            return false;
        }
    }
}