package com.epam.edp.demo.model;


import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@DynamoDbBean
public class Waiters {

    private String email;
    private String locationId;
    private String serviceRating;


    @DynamoDbPartitionKey
    @DynamoDbAttribute(value = "email")
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @DynamoDbAttribute(value = "locationId")
    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    @DynamoDbAttribute(value = "serviceRating")
    public String getServiceRating() {
        return serviceRating;
    }

    public void setServiceRating(String serviceRating) {
        this.serviceRating = serviceRating;
    }

    public Waiters() {
    }

    public Waiters(String email, String locationId, String serviceRating) {
        this.email = email;
        this.locationId = locationId;
        this.serviceRating = serviceRating;
    }
}
