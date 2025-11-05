package com.epam.edp.demo.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.util.UUID;

@DynamoDbBean
public class Reservations {
    private String reservationId;
    private String customerEmail;
    private String date;
    private String locationId;
    private String numberOfGuests;
    private String preOrderId;
    private String secretCode;
    private String slotId;
    private String status;
    private String tableId;
    private String waiterEmail;

    @DynamoDbPartitionKey
    @DynamoDbAttribute(value = "reservationId")
    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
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

    @DynamoDbAttribute(value = "numberOfGuests")
    public String getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(String numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    @DynamoDbAttribute(value = "preOrderId")
    public String getPreOrderId() {
        return preOrderId;
    }

    public void setPreOrderId(String preOrderId) {
        this.preOrderId = preOrderId;
    }

    @DynamoDbAttribute(value = "secretCode")
    public String getSecretCode() {
        return secretCode;
    }

    public void setSecretCode(String secretCode) {
        this.secretCode = secretCode;
    }

    @DynamoDbAttribute(value = "slotId")
    public String getSlotId() {
        return slotId;
    }

    public void setSlotId(String slotId) {
        this.slotId = slotId;
    }

    @DynamoDbAttribute(value = "status")
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @DynamoDbAttribute(value = "tableId")
    public String getTableId() {
        return tableId;
    }

    public void setTableId(String tableId) {
        this.tableId = tableId;
    }

    @DynamoDbAttribute(value = "waiterEmail")
    public String getWaiterEmail() {
        return waiterEmail;
    }

    public void setWaiterEmail(String waiterEmail) {
        this.waiterEmail = waiterEmail;
    }

    public Reservations() {
    }

    public Reservations(String reservationId, String customerEmail, String date, String locationId, String numberOfGuests, String preOrderId, String secretCode, String slotId, String status, String tableId, String waiterEmail) {
        this.reservationId = reservationId;
        this.customerEmail = customerEmail;
        this.date = date;
        this.locationId = locationId;
        this.numberOfGuests = numberOfGuests;
        this.preOrderId = preOrderId;
        this.secretCode = secretCode;
        this.slotId = slotId;
        this.status = status;
        this.tableId = tableId;
        this.waiterEmail = waiterEmail;
    }
}
