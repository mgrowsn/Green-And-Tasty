package com.epam.edp.demo.repository;

import com.epam.edp.demo.exception.UnprocessableException;
import com.epam.edp.demo.model.Feedbacks;
import com.epam.edp.demo.model.Locations;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.List;
import java.util.Map;

@Repository
public class GetLocationFeedbackRepository {

    private static final Logger log = LoggerFactory.getLogger(GetLocationFeedbackRepository.class);
    private final DynamoDbEnhancedClient enhancedClient;

    @Value("${Feedbacks-Table}")
    private String feedbackTableName;

    @Value("${Locations-Table}")
    private String locationTableName;

    private DynamoDbTable<Feedbacks> feedbackTable;

    private DynamoDbTable<Locations> locationTable;

    public GetLocationFeedbackRepository(DynamoDbEnhancedClient enhancedClient) {
        this.enhancedClient = enhancedClient;
    }

    @PostConstruct
    public void init() {
        this.feedbackTable = enhancedClient.table(feedbackTableName, TableSchema.fromBean(Feedbacks.class));
        this.locationTable = enhancedClient.table(locationTableName, TableSchema.fromBean(Locations.class));
    }

    /**
     * Returns -1 if location doesn't exist, -2 if feedback type is invalid, else returns count.
     */
    public long countFeedbackByLocationAndType(String locationId, String type) {
        try {
            // 1. Validate location existence
            Locations location = locationTable.getItem(r -> r.key(k -> k.partitionValue(locationId)));

            if (location == null || location.getLocationId() == null) {
                log.warn("Location {} not found", locationId);
                return -1;
            }

            // 2. Validate type
            if (!type.equalsIgnoreCase("SERVICE_EXPERIENCE") && !type.equalsIgnoreCase("CUISINE_EXPERIENCE")) {
                log.warn("Invalid feedback type: {}", type);
                return -2;
            }

            // 3. Count feedback
            Expression filter = Expression.builder()
                    .expression("locationId = :loc AND #type = :t")
                    .expressionValues(Map.of(
                            ":loc", AttributeValue.builder().s(locationId).build(),
                            ":t", AttributeValue.builder().s(type).build()))
                    .expressionNames(Map.of("#type", "type")) // 'type' is reserved
                    .build();

            ScanEnhancedRequest request = ScanEnhancedRequest.builder()
                    .filterExpression(filter)
                    .build();

            long count = feedbackTable.scan(request).items().stream().count();
            log.info("Feedback count for location {} and type {} is {}", locationId, type, count);

            return count;

        } catch (Exception e) {
            throw new UnprocessableException( e.getMessage());
        }
    }

    /**
     * Gets all feedbacks for a given location and type. No validation here (done in service).
     */
    public List<Feedbacks> getFeedbackByLocationAndType(String locationId, String type) {
        try {
            Expression filter = Expression.builder()
                    .expression("locationId = :loc AND #type = :t")
                    .expressionValues(Map.of(
                            ":loc", AttributeValue.builder().s(locationId).build(),
                            ":t", AttributeValue.builder().s(type).build()))
                    .expressionNames(Map.of("#type", "type"))
                    .build();

            ScanEnhancedRequest request = ScanEnhancedRequest.builder()
                    .filterExpression(filter)
                    .build();

            List<Feedbacks> feedbacks = feedbackTable.scan(request).items().stream().toList();
            log.info("Fetched {} feedback(s) from DB for locationId={}, type={}", feedbacks.size(), locationId, type);
            return feedbacks;

        } catch (Exception e) {
            throw new UnprocessableException(e.getMessage());
        }
    }

}
