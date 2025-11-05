package com.epam.edp.demo.model;


import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@DynamoDbBean
public class Dishes {

    private String dishId;
    private String calories;
    private String carbohydrates;
    private String dishDescription;
    private String dishFrequency;
    private String dishName;
    private String dishType;
    private String fats;
    private String imageUrl;
    private String locationId;
    private String price;
    private String proteins;
    private String state;
    private String vitamins;
    private String weight;
    private String saleCount;

    @DynamoDbPartitionKey
    @DynamoDbAttribute(value = "dishId")
    public String getDishId() {
        return dishId;
    }

    public void setDishId(String dishId) {
        this.dishId = dishId;
    }

    @DynamoDbAttribute(value = "calories")
    public String getCalories() {
        return calories;
    }

    public void setCalories(String calories) {
        this.calories = calories;
    }

    @DynamoDbAttribute(value = "carbohydrates")
    public String getCarbohydrates() {
        return carbohydrates;
    }

    public void setCarbohydrates(String carbohydrates) {
        this.carbohydrates = carbohydrates;
    }

    @DynamoDbAttribute(value = "dishDescription")
    public String getDishDescription() {
        return dishDescription;
    }

    public void setDishDescription(String dishDescription) {
        this.dishDescription = dishDescription;
    }

    @DynamoDbAttribute(value = "dishFrequency")
    public String getDishFrequency() {
        return dishFrequency;
    }

    public void setDishFrequency(String dishFrequency) {
        this.dishFrequency = dishFrequency;
    }

    @DynamoDbAttribute(value = "dishName")
    public String getDishName() {
        return dishName;
    }

    public void setDishName(String dishName) {
        this.dishName = dishName;
    }

    @DynamoDbAttribute(value = "dishType")
    public String getDishType() {
        return dishType;
    }

    public void setDishType(String dishType) {
        this.dishType = dishType;
    }

    @DynamoDbAttribute(value = "fats")
    public String getFats() {
        return fats;
    }

    public void setFats(String fats) {
        this.fats = fats;
    }

    @DynamoDbAttribute(value = "imageUrl")
    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }


    @DynamoDbAttribute(value = "locationId")
    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    @DynamoDbAttribute(value = "price")
    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    @DynamoDbAttribute(value = "proteins")
    public String getProteins() {
        return proteins;
    }

    public void setProteins(String proteins) {
        this.proteins = proteins;
    }

    @DynamoDbAttribute(value = "state")
    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    @DynamoDbAttribute(value = "vitamins")
    public String getVitamins() {
        return vitamins;
    }

    public void setVitamins(String vitamins) {
        this.vitamins = vitamins;
    }

    @DynamoDbAttribute(value = "weight")
    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    @DynamoDbAttribute(value = "saleCount")
    public String getSaleCount() {
        return saleCount;
    }

    public void setSaleCount(String saleCount) {
        this.saleCount = saleCount;
    }

    public Dishes() {
    }

    public Dishes(String dishId, String calories, String carbohydrates, String dishDescription, String dishFrequency, String dishName, String dishType, String fats, String imageUrl, String locationId, String price, String proteins, String state, String vitamins, String weight,String saleCount) {
        this.dishId = dishId;
        this.calories = calories;
        this.carbohydrates = carbohydrates;
        this.dishDescription = dishDescription;
        this.dishFrequency = dishFrequency;
        this.dishName = dishName;
        this.dishType = dishType;
        this.fats = fats;
        this.imageUrl = imageUrl;
        this.locationId = locationId;
        this.price = price;
        this.proteins = proteins;
        this.state = state;
        this.vitamins = vitamins;
        this.weight = weight;
        this.saleCount = saleCount;
    }
}
