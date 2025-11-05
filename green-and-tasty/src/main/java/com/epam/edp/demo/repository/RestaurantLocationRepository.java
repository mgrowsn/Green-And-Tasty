package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.Locations;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.model.DynamoDbException;

import java.util.ArrayList;
import java.util.List;

@Repository
public class RestaurantLocationRepository {
    private static final Logger log = LoggerFactory.getLogger(RestaurantLocationRepository.class);

    private final DynamoDbEnhancedClient enhancedClient;
    private final String tableName;

    @Autowired
    public RestaurantLocationRepository(
            DynamoDbEnhancedClient enhancedClient,
            @Value("${Locations-Table}") String tableName) {  // Changed to match application.properties
        this.enhancedClient = enhancedClient;
        this.tableName = tableName;
        log.info("RestaurantLocationRepository initialized with table name: {}", tableName);
    }

    // Rest of the code remains the same
    public List<Locations> findAll() {
        log.info("Finding all locations from DynamoDB table: {}", tableName);
        try {
            DynamoDbTable<Locations> table = enhancedClient.table(tableName, TableSchema.fromBean(Locations.class));
            return table.scan().items().stream().toList();
        } catch (DynamoDbException e) {
            log.error("Error fetching locations from DynamoDB", e);
            return new ArrayList<>();
        }
    }

    public Locations findById(String locationId) {
        log.info("Finding location by ID: {}", locationId);
        try {
            DynamoDbTable<Locations> table = enhancedClient.table(tableName, TableSchema.fromBean(Locations.class));
            Key key = Key.builder()
                    .partitionValue(locationId)
                    .build();
            return table.getItem(key);
        } catch (DynamoDbException e) {
            log.error("Error finding location by ID: {}", locationId, e);
            return null;
        }
    }

    public boolean existsById(String locationId) {
        return findById(locationId) != null;
    }
}