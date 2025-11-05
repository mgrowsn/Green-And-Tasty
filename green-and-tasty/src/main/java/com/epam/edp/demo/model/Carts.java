package com.epam.edp.demo.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.util.List;
import java.util.Map;

@DynamoDbBean
public class Carts {
    private String orderId;
    private String customerEmail;
    private String reservationId;
    private String date;
    private String timeSlot;
    private String address;
    private String state;
    private String locationId;
    private List<Map<String, String>> orderItems;

    @DynamoDbSortKey
    @DynamoDbAttribute(value = "id")
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute(value = "customerEmail")
    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    @DynamoDbAttribute(value = "reservationId")
    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    @DynamoDbAttribute(value = "date")
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    @DynamoDbAttribute(value = "timeSlot")
    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    @DynamoDbAttribute(value = "address")
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @DynamoDbAttribute(value = "state")
    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    @DynamoDbAttribute(value = "locationId")
    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    @DynamoDbAttribute(value = "orderItems")
    public List<Map<String, String>> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<Map<String, String>> orderItems) {
        this.orderItems = orderItems;
    }

    @Override
    public String toString() {
        return "Carts{" +
                "orderId='" + orderId + '\'' +
                ", customerEmail='" + customerEmail + '\'' +
                ", reservationId='" + reservationId + '\'' +
                ", date='" + date + '\'' +
                ", timeSlot='" + timeSlot + '\'' +
                ", address='" + address + '\'' +
                ", state='" + state + '\'' +
                ", locationId='" + locationId + '\'' +
                ", orderItems=" + orderItems +
                '}';
    }

}
