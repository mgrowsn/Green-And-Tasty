package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.Reservations;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ReservationRepository {

    @Value("${Reservations-Table}")
    private String reservationTable;

    private final DynamoDbEnhancedClient enhancedClient;



    public Optional<Reservations> findById(String reservationId) {
        DynamoDbTable<Reservations> table = enhancedClient.table(reservationTable, TableSchema.fromBean(Reservations.class));

        Key key = Key.builder()
                .partitionValue(reservationId)
                .build();

        Reservations reservation = table.getItem(key);
        return Optional.ofNullable(reservation);
    }

    public void save(Reservations reservation) {
        DynamoDbTable<Reservations> table = enhancedClient.table(reservationTable, TableSchema.fromBean(Reservations.class));
        table.putItem(reservation);
    }
}