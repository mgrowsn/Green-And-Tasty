package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.Dishes;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CartDishRepository {

    @Value("${Dishes-Table}")
    private String dishesTable;

    private final DynamoDbEnhancedClient enhancedClient;

    public List<Dishes> findByLocationId(String locationId) {
        DynamoDbTable<Dishes> table = enhancedClient.table(dishesTable, TableSchema.fromBean(Dishes.class));

        // First collect all items to a list, then filter
        return table.scan(ScanEnhancedRequest.builder().build())
                .items()
                .stream() // Convert to a stream first
                .filter(dish -> dish.getLocationId().equals(locationId))
                .toList();
    }

    public Optional<Dishes> findById(String dishId) {
        DynamoDbTable<Dishes> table = enhancedClient.table(dishesTable, TableSchema.fromBean(Dishes.class));

        Key key = Key.builder()
                .partitionValue(dishId)
                .build();

        Dishes dish = table.getItem(key);
        return Optional.ofNullable(dish);
    }
}