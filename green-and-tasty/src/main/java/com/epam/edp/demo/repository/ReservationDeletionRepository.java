package com.epam.edp.demo.repository;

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

@Repository
@RequiredArgsConstructor
public class ReservationDeletionRepository
{
    private static final Logger log = LoggerFactory.getLogger(ReservationDeletionRepository.class);
    @Value("${Reservations-Table}")
    private String reservationTableName;

    private final DynamoDbEnhancedClient enhancedClient;

    /**
     * Get a reservation by ID
     * @param reservationId The reservation ID
     * @return The reservation details, or null if not found
     */
    public Reservations getReservationById(String reservationId)
    {
        try {
            log.info("Getting reservation with ID: {}", reservationId);

            DynamoDbTable<Reservations> reservationTable = enhancedClient.table(
                    reservationTableName,
                    TableSchema.fromBean(Reservations.class));

            Key key = Key.builder().partitionValue(reservationId).build();

            Reservations reservation = reservationTable.getItem(key);

            if (reservation == null) {
                log.warn("Reservation not found with ID: {}", reservationId);
                return null;
            }

            log.info("Found reservation with ID: {}", reservationId);
            return reservation;
        } catch (Exception e) {
            log.error("Error getting reservation by ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error retrieving reservation", e);
        }
    }

    /**
     * Update the status of a reservation to Cancelled
     * @param reservationId The reservation ID
     * @return true if the update was successful
     */
    public boolean cancelReservation(String reservationId, String status)
    {
        try {
            log.info("Cancelling reservation with ID: {}", reservationId);

            DynamoDbTable<Reservations> reservationTable = enhancedClient.table(
                    reservationTableName,
                    TableSchema.fromBean(Reservations.class));

            Key key = Key.builder().partitionValue(reservationId).build();
            Reservations reservation = reservationTable.getItem(key);

            if (reservation == null)
            {
                log.warn("Reservation not found for cancellation: {}", reservationId);
                return false;
            }

            reservation.setStatus(status);

            reservationTable.updateItem(reservation);

            log.info("Successfully cancelled reservation: {}", reservationId);
            return true;
        } catch (Exception e) {
            log.error("Error cancelling reservation: {}", e.getMessage(), e);
            throw new RuntimeException("Error cancelling reservation", e);
        }
    }
}