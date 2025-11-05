package com.epam.edp.demo.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@DynamoDbBean
public class Orders {

    private String orderId;
    private String address;
    private String customerEmail;
    private String date;
    private List<Map<String,String>> dishItems;
    private String locationId;
    private String reservationId;
    private String state;
    private String timeSlot;

    @DynamoDbPartitionKey
    @DynamoDbAttribute(value = "orderId")
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    @DynamoDbAttribute(value = "address")
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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

    @DynamoDbAttribute(value = "dishItems")
    public List<Map<String, String>> getDishItems() {
        List<Map<String, String>> copiedList = new ArrayList<>();

        for (Map<String, String> item : dishItems) {
            copiedList.add(new HashMap<>(item)); // Shallow copy of each map
        }

        return copiedList;
    }

    public void setDishItems(List<Map<String, String>> dishItems) {
        List<Map<String, String>> copiedList = new ArrayList<>();

        for (Map<String, String> item : dishItems) {
            copiedList.add(new HashMap<>(item)); // Shallow copy of each map
        }

        this.dishItems = copiedList;
    }

    @DynamoDbAttribute(value = "locationId")
    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    @DynamoDbAttribute(value = "reservationId")
    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    @DynamoDbAttribute(value = "state")
    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    @DynamoDbAttribute(value = "timeSlot")
    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public Orders() {
    }

}
