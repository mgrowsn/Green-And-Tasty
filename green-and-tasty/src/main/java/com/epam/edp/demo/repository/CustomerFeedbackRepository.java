package com.epam.edp.demo.repository;


import com.epam.edp.demo.dto_request.CustomerFeedbackRequest;
import com.epam.edp.demo.exception.BadRequestException;
import com.epam.edp.demo.exception.ConflictException;
import com.epam.edp.demo.exception.ForbiddenException;
import com.epam.edp.demo.exception.UnauthorizedException;
import com.epam.edp.demo.model.Feedbacks;
import com.epam.edp.demo.model.Reservations;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class CustomerFeedbackRepository {
    @Value("${Reservations-Table}")
    private String reservationsTable;
    @Value("${Feedbacks-Table}")
    private String feedbacksTable;

    private String finalFeedbackId = "";

    private final DynamoDbEnhancedClient enhancedClient;

    private static Logger log = LoggerFactory.getLogger(CustomerFeedbackRepository.class);

    public String createFeedback(Feedbacks customerFromDB) {
        try {
            boolean feedbackExists = feedbackExists(customerFromDB.getReservationId(), customerFromDB.getType());
            if (!feedbackExists) {
                // Set the feedbackId and current date
                String feedbackId = customerFromDB.getFeedbackId();
                customerFromDB.setDate(LocalDate.now().toString());

                // Get the enhanced client table
                DynamoDbTable<Feedbacks> feedbackTableClient =
                        enhancedClient.table(feedbacksTable, TableSchema.fromBean(Feedbacks.class));

                // Put the new item
                feedbackTableClient.putItem(customerFromDB);

                return feedbackId;
            } else {
                return "Feedback already exists";
            }
        } catch (Exception e) {
            log.info("Exception occurred in createFeedback: {}", e.getMessage(), e);
            throw e;
        }
    }


    public String updateTheFeedback(Feedbacks customerFeedback) {

        boolean feedbackExists = feedbackExists(customerFeedback.getReservationId(), customerFeedback.getType());
        if (!feedbackExists) {
            return "Feedback Not Found";
        }

        // Get values
        String comment = customerFeedback.getComment();
        String rating = customerFeedback.getRating();
        String feedbackId = finalFeedbackId;

        // Prepare the update item
        DynamoDbTable<Feedbacks> table = enhancedClient.table(feedbacksTable, TableSchema.fromBean(Feedbacks.class));
        Feedbacks feedback = table.getItem(Key.builder().partitionValue(feedbackId).build());

        if (feedback == null) {
            return "Feedback Not Found";
        }

        boolean hasUpdates = false;

        if (comment != null && !comment.trim().isEmpty()) {
            feedback.setComment(comment);
            hasUpdates = true;
        }

        if (rating != null && !rating.trim().isEmpty()) {
            feedback.setRating(rating);
            hasUpdates = true;
        }

        if (hasUpdates) {
            feedback.setDate(LocalDate.now().toString());
            table.updateItem(feedback);
            log.info("Successfully updated feedback with ID: {}", feedbackId);
            return feedbackId;
        } else {
            log.info("No updates provided for feedback with ID: {}", feedbackId);
            return null;
        }
    }

    public List<Feedbacks> getAllReservations(String reservationId) {
        try {
            // Reference to the table
            DynamoDbTable<Feedbacks> table = enhancedClient.table(feedbacksTable, TableSchema.fromBean(Feedbacks.class));

            // Build filter expression
            Expression filterExpression = Expression.builder()
                    .expression("reservationId = :reservationId")
                    .expressionValues(Map.of(
                            ":reservationId", AttributeValue.builder().s(reservationId).build()
                    ))
                    .build();

            // Perform the scan with filter
            ScanEnhancedRequest scanRequest = ScanEnhancedRequest.builder()
                    .filterExpression(filterExpression)
                    .build();

            List<Feedbacks> feedbacks = new ArrayList<>();
            table.scan(scanRequest).items().forEach(feedbacks::add);

            log.info("Fetched {} feedbacks for reservationId: {}", feedbacks.size(), reservationId);
            return feedbacks;

        } catch (Exception e) {
            log.error("Error scanning for reservationId {}: {}", reservationId, e.getMessage(), e);
            throw new RuntimeException("Failed to fetch reservations", e);
        }
    }



    // HELPER METHODS
    public Reservations checkForReservation(CustomerFeedbackRequest request, String customerEmail, String method) {

        String reservationId = request.getReservationId();

        // Get the Enhanced Client table for Booking
        DynamoDbTable<Reservations> bookingTableClient = enhancedClient.table(reservationsTable, TableSchema.fromBean(Reservations.class));

        // Retrieve booking by reservationId (primary key)
        Reservations booking = bookingTableClient.getItem(r -> r.key(k -> k.partitionValue(reservationId)));

        if (booking == null) {
            throw new BadRequestException("Reservation Not Found");
        }

        if (!customerEmail.equals(booking.getCustomerEmail())) {
            throw new UnauthorizedException("You are not authorised to provide feedback for this reservation");
        }

        if ("Cancelled".equals(booking.getStatus())) {
            throw new ConflictException("You are not allowed to provide feedback before cancelled reservations");
        }

        if ("create".equals(method) && !"In Progress".equals(booking.getStatus())) {
            throw new ForbiddenException("You are not allowed to provide feedback before reservation timings");
        }

        if ("update".equals(method) && !"Finished".equals(booking.getStatus())) {
            throw new ConflictException("You are not allowed to Update feedback before reservation is finished");
        }

        // Build Reservation response
        Reservations r = new Reservations();
        r.setCustomerEmail(customerEmail);
        r.setWaiterEmail(booking.getWaiterEmail());
        r.setReservationId(reservationId);
        r.setLocationId(booking.getLocationId());

        return r;

    }

    public boolean feedbackExists(String reservationId, String type) {
        DynamoDbTable<Feedbacks> table = enhancedClient.table(feedbacksTable, TableSchema.fromBean(Feedbacks.class));

        Expression filterExpression = Expression.builder()
                .expression("reservationId = :reservationId AND #typeAttr = :typeAttr")
                .expressionValues(Map.of(
                        ":reservationId", AttributeValue.builder().s(reservationId).build(),
                        ":typeAttr", AttributeValue.builder().s(type).build()
                ))
                .expressionNames(Map.of("#typeAttr", "type"))
                .build();

        // Manual pagination
        Map<String, AttributeValue> lastEvaluatedKey = null;
        boolean exists = false;
        do {
            ScanEnhancedRequest.Builder scanBuilder = ScanEnhancedRequest.builder()
                    .filterExpression(filterExpression)
                    .limit(1); // Stop at first match

            if (lastEvaluatedKey != null && !lastEvaluatedKey.isEmpty()) {
                scanBuilder.exclusiveStartKey(lastEvaluatedKey);
            }
            // PageIterable for paginated scan
            PageIterable<Feedbacks> pages = table.scan(scanBuilder.build());

            // Process first page only (because limit = 1)
            for (Page<Feedbacks> page : pages) {
                List<Feedbacks> items = page.items();
                log.info("Scanned {} items", items.size());

                if (!items.isEmpty()) {
                    finalFeedbackId = items.get(0).getFeedbackId();
                    exists = true;
                    break;
                }

                lastEvaluatedKey = page.lastEvaluatedKey();
                if (lastEvaluatedKey == null || lastEvaluatedKey.isEmpty()) {
                    break;
                }
            }

        } while (!exists && lastEvaluatedKey != null && !lastEvaluatedKey.isEmpty());

        log.info("Feedback exists for reservationId={} and type={}: {}", reservationId, type, exists);
        return exists;
    }

    public boolean checkReservationForEmail(String reservationId, String customerEmail) {
        try {
            // Get a reference to the table
            DynamoDbTable<Reservations> table = enhancedClient.table(reservationsTable, TableSchema.fromBean(Reservations.class));

            // Retrieve the reservation item by reservationId (partition key)
            Reservations reservation = table.getItem(Key.builder().partitionValue(reservationId).build());

            if (reservation == null) {
                throw new Exception("Reservation Not found");
            }

            return customerEmail.equals(reservation.getCustomerEmail());

        } catch (Exception e) {
            log.error("Exception occurred in checkReservationForEmail", e);
            throw new BadRequestException("Wrong Reservation Id Passed");
        }
    }
}