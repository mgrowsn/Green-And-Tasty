package com.epam.edp.demo.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.util.List;

@DynamoDbBean
public class Locations {
    private String locationId;
    private String address;
    private String averageOccupancy;
    private String description;
    private String imageUrl;
    private List<String> listOfDishes;
    private String rating;
    private String totalCapacity;

    @DynamoDbPartitionKey
    @DynamoDbAttribute(value = "locationId")
    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    @DynamoDbAttribute(value = "address")
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @DynamoDbAttribute(value = "averageOccupancy")
    public String getAverageOccupancy() {
        return averageOccupancy;
    }

    public void setAverageOccupancy(String averageOccupancy) {
        this.averageOccupancy = averageOccupancy;
    }

    @DynamoDbAttribute(value = "description")
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @DynamoDbAttribute(value = "imageUrl")
    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    @DynamoDbAttribute(value = "listOfDishes")
    public List<String> getListOfDishes() {
        return listOfDishes;
    }

    public void setListOfDishes(List<String> listOfDishes) {
        this.listOfDishes = listOfDishes;
    }

    @DynamoDbAttribute(value = "rating")
    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    @DynamoDbAttribute(value = "totalCapacity")
    public String getTotalCapacity() {
        return totalCapacity;
    }

    public void setTotalCapacity(String totalCapacity) {
        this.totalCapacity = totalCapacity;
    }

    public Locations() {
    }

    public Locations(String locationId, String address, String averageOccupancy, String description, String imageUrl, List<String> listOfDishes, String rating, String totalCapacity) {
        this.locationId = locationId;
        this.address = address;
        this.averageOccupancy = averageOccupancy;
        this.description = description;
        this.imageUrl = imageUrl;
        this.listOfDishes = listOfDishes;
        this.rating = rating;
        this.totalCapacity = totalCapacity;
    }
}
