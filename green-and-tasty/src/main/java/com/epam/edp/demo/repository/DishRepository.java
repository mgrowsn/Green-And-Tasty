package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.Dishes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DishRepository {
    private static final Logger log = LoggerFactory.getLogger(DishRepository.class);

    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;

    @Value("${Dishes-Table}")
    private String dishesTableName;



    /**
     * Fetch all dishes from the DynamoDB table.
     *
     * @return List of all dishes.
     */
    public List<Dishes> getAllDishes() {
        try {
            DynamoDbTable<Dishes> dishesTable= dynamoDbEnhancedClient.table(dishesTableName, TableSchema.fromBean(Dishes.class));
            log.info("Fetching all dishes from table");

            // Use the Enhanced DynamoDB Client to scan the table
            ScanEnhancedRequest scanRequest = ScanEnhancedRequest.builder().build();
            List<Dishes> dishes = dishesTable.scan(scanRequest)
                    .items()
                    .stream()
                    .toList();

            log.info("Successfully retrieved {} dishes", dishes.size());
            return dishes;
        } catch (Exception e) {
            log.error("Error retrieving dishes from DynamoDB: {}", e.getMessage(), e);
            return List.of();
        }
    }

    /**
     * Fetch dishes by their type.
     *
     * @param dishType The type of the dish to filter by.
     * @return List of dishes matching the given type.
     */
    public List<Dishes> getDishesByType(String dishType) {
        try {
            DynamoDbTable<Dishes> dishesTable= dynamoDbEnhancedClient.table(dishesTableName, TableSchema.fromBean(Dishes.class));
            if (dishType == null || dishType.trim().isEmpty()) {
                log.warn("Empty dish type provided, returning all dishes");
                return getAllDishes();
            }

            String normalizedDishType = dishType.trim();
            log.info("Fetching dishes by type: '{}'", normalizedDishType);

            // Query the table using a conditional expression
            List<Dishes> filteredDishes = dishesTable.scan()
                    .items()
                    .stream()
                    .filter(dish -> dish.getDishType() != null &&
                            dish.getDishType().trim().equalsIgnoreCase(normalizedDishType))
                    .toList();

            log.info("Successfully filtered {} dishes of type: '{}'", filteredDishes.size(), normalizedDishType);
            return filteredDishes;
        } catch (Exception e) {
            log.error("Error retrieving dishes by type from DynamoDB: {}", e.getMessage(), e);
            return List.of();
        }
    }

    /**
     * Fetch a dish by its ID.
     *
     * @param id The ID of the dish to fetch.
     * @return The dish with the given ID, or null if not found.
     */
    public Dishes getDishById(String id) {
        try {
            DynamoDbTable<Dishes> dishesTable= dynamoDbEnhancedClient.table(dishesTableName, TableSchema.fromBean(Dishes.class));
            log.info("Fetching dish by ID: {}", id);

            // Use the Enhanced DynamoDB Client to get the item by key
            Key key = Key.builder().partitionValue(id).build();
            Dishes dish = dishesTable.getItem(r -> r.key(key));

            if (dish == null) {
                log.info("No dish found with ID: {}", id);
                return null;
            }

            log.info("Successfully retrieved dish with ID: {}", id);
            return dish;
        } catch (Exception e) {
            log.error("Error retrieving dish by ID from DynamoDB: {}", e.getMessage(), e);
            return null;
        }
    }
}