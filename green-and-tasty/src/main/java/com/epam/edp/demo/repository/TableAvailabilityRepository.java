package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.Reservations;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.DynamoDbException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class TableAvailabilityRepository {
    private static final Logger log = LoggerFactory.getLogger(TableAvailabilityRepository.class);

    private final DynamoDbEnhancedClient enhancedClient;
    private final String tableName;

    @Autowired
    public TableAvailabilityRepository(
            DynamoDbEnhancedClient enhancedClient,
            @Value("${Reservations-Table}") String tableName) {  // Changed to match application.properties
        this.enhancedClient = enhancedClient;
        this.tableName = tableName;
        log.info("TableAvailabilityRepository initialized with table name: {}", tableName);
    }

    // Rest of the code remains the same
    public List<Reservations> findByDate(LocalDate date) {
        log.info("Finding reservations for date: {}", date);
        try {
            DynamoDbTable<Reservations> table = enhancedClient.table(tableName, TableSchema.fromBean(Reservations.class));

            // Create expression for filtering by date
            Map<String, AttributeValue> expressionValues = new HashMap<>();
            expressionValues.put(":dateValue", AttributeValue.builder().s(date.toString()).build());

            // Use expression attribute names to handle reserved keyword 'date'
            Map<String, String> expressionNames = new HashMap<>();
            expressionNames.put("#dateAttr", "date");

            Expression filterExpression = Expression.builder()
                    .expression("#dateAttr = :dateValue")
                    .expressionNames(expressionNames)
                    .expressionValues(expressionValues)
                    .build();

            ScanEnhancedRequest scanRequest = ScanEnhancedRequest.builder()
                    .filterExpression(filterExpression)
                    .build();

            return table.scan(scanRequest).items().stream().toList();
        } catch (DynamoDbException e) {
            log.error("Error fetching reservations by date from DynamoDB: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    public List<Reservations> findByEmail(String email) {
        log.info("Finding reservations for email: {}", email);
        try {
            DynamoDbTable<Reservations> table = enhancedClient.table(tableName, TableSchema.fromBean(Reservations.class));

            // Create expression for filtering by email
            Map<String, AttributeValue> expressionValues = new HashMap<>();
            expressionValues.put(":emailValue", AttributeValue.builder().s(email).build());

            Expression filterExpression = Expression.builder()
                    .expression("customerEmail = :emailValue")
                    .expressionValues(expressionValues)
                    .build();

            ScanEnhancedRequest scanRequest = ScanEnhancedRequest.builder()
                    .filterExpression(filterExpression)
                    .build();

            return table.scan(scanRequest).items().stream().toList();
        } catch (DynamoDbException e) {
            log.error("Error fetching reservations by email from DynamoDB: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
}