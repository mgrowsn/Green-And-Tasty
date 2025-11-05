package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.Dinings;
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
public class DiningRepository {
    private static final Logger log = LoggerFactory.getLogger(DiningRepository.class);

    private final DynamoDbEnhancedClient enhancedClient;
    private final String tableName;

    @Autowired
    public DiningRepository(
            DynamoDbEnhancedClient enhancedClient,
            @Value("${Dinings-Table}") String tableName) {  // Changed to match application.properties
        this.enhancedClient = enhancedClient;
        this.tableName = tableName;
        log.info("DiningRepository initialized with table: {}", tableName);
    }

    // Rest of the code remains the same
    public List<Dinings> findAll() {
        log.info("Finding all dining tables");
        try {
            DynamoDbTable<Dinings> table = enhancedClient.table(tableName, TableSchema.fromBean(Dinings.class));
            return table.scan().items().stream().toList();
        } catch (DynamoDbException e) {
            log.error("Error finding all dining tables", e);
            return new ArrayList<>();
        }
    }

    public List<Dinings> findByLocationId(String locationId) {
        log.info("Finding dining tables by locationId: {}", locationId);
        try {
            // Since DynamoDB doesn't support filtering in the query directly for non-key attributes,
            // we'll scan and filter in the application
            DynamoDbTable<Dinings> table = enhancedClient.table(tableName, TableSchema.fromBean(Dinings.class));

            // If we have a Global Secondary Index on locationId, we could use that instead
            // For now, we'll scan and filter
            return table.scan().items().stream()
                    .filter(dining -> locationId.equals(dining.getLocationId()))
                    .toList();
        } catch (DynamoDbException e) {
            log.error("Error finding dining tables by locationId: {}", locationId, e);
            return new ArrayList<>();
        }
    }

    public Dinings findById(String tableId) {
        log.info("Finding dining table by ID: {}", tableId);
        try {
            DynamoDbTable<Dinings> table = enhancedClient.table(tableName, TableSchema.fromBean(Dinings.class));
            // Create a key with the partition value
            Key key = Key.builder()
                    .partitionValue(tableId)
                    .build();
            return table.getItem(key);
        } catch (DynamoDbException e) {
            log.error("Error finding dining table by ID: {}", tableId, e);
            return null;
        }
    }
}