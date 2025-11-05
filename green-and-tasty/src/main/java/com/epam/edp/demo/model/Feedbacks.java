package com.epam.edp.demo.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@DynamoDbBean
public class Feedbacks {
    private String feedbackId;
    private String comment;
    private String customerEmail;
    private String date;
    private String locationId;
    private String rating;
    private String reservationId;
    private String type;
    private String waiterEmail;

    @DynamoDbPartitionKey
    @DynamoDbAttribute(value = "feedbackId")
    public String getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(String feedbackId) {
        this.feedbackId = feedbackId;
    }

    @DynamoDbAttribute(value = "comment")
    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    @DynamoDbAttribute(value = "customerEmail")
    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    @DynamoDbAttribute(value = "date")
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    @DynamoDbAttribute(value = "locationId")
    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    @DynamoDbAttribute(value = "rating")
    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    @DynamoDbAttribute(value = "reservationId")
    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    @DynamoDbAttribute(value = "type")
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @DynamoDbAttribute(value = "waiterEmail")
    public String getWaiterEmail() {
        return waiterEmail;
    }

    public void setWaiterEmail(String waiterEmail) {
        this.waiterEmail = waiterEmail;
    }

    public Feedbacks() {
    }

    public Feedbacks(String feedbackId, String comment, String customerEmail, String date, String locationId, String rating, String reservationId, String type, String waiterEmail) {
        this.feedbackId = feedbackId;
        this.comment = comment;
        this.customerEmail = customerEmail;
        this.date = date;
        this.locationId = locationId;
        this.rating = rating;
        this.reservationId = reservationId;
        this.type = type;
        this.waiterEmail = waiterEmail;
    }
}

