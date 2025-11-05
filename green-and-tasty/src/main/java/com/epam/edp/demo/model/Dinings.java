package com.epam.edp.demo.model;


import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@DynamoDbBean
public class Dinings {
    private String tableId;
    private String capacity;
    private String locationId;
    private String tableNumber;

    @DynamoDbPartitionKey
    @DynamoDbAttribute(value = "tableId")
    public String getTableId() {
        return tableId;
    }

    public void setTableId(String tableId) {
        this.tableId = tableId;
    }

    @DynamoDbAttribute(value = "capacity")
    public String getCapacity() {
        return capacity;
    }

    public void setCapacity(String capacity) {
        this.capacity = capacity;
    }

    @DynamoDbAttribute(value = "locationId")
    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    @DynamoDbAttribute(value = "tableNumber")
    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }


    public Dinings() {
    }

    public Dinings(String tableId, String capacity, String locationId, String tableNumber) {
        this.tableId = tableId;
        this.capacity = capacity;
        this.locationId = locationId;
        this.tableNumber = tableNumber;
    }
}
