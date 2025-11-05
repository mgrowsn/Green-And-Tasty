package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.Locations;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class LocationRepository {

    @Value("${Locations-Table}")
    private String locationTable;

    private final DynamoDbEnhancedClient enhancedClient;

    /**
     * Get all locations
     *
     * @return List of all locations
     */
    public List<Locations> getAllLocations() {
        DynamoDbTable<Locations> table = enhancedClient.table(locationTable, TableSchema.fromBean(Locations.class));

        return table.scan(ScanEnhancedRequest.builder().build())
                .items()
                .stream()
                .toList();
    }

    /**
     * Get a location by its ID
     *
     * @param locationId The location ID
     * @return The location or null if not found
     */
    public Locations getLocationById(String locationId) {
        DynamoDbTable<Locations> table = enhancedClient.table(locationTable, TableSchema.fromBean(Locations.class));

        Key key = Key.builder()
                .partitionValue(locationId)
                .build();

        return table.getItem(key);
    }
}