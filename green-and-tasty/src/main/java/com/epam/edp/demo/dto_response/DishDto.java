package com.epam.edp.demo.dto_response;

public class DishDto {
    private String id;
    private String name;
    private String previewImageUrl;
    private String price;
    private String state;
    private String weight;

    public DishDto(String id, String weight, String state, String price, String previewImageUrl, String name) {
        this.id = id;
        this.weight = weight;
        this.state = state;
        this.price = price;
        this.previewImageUrl = previewImageUrl;
        this.name = name;
    }

    public DishDto() {

    }

    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getPreviewImageUrl() {
        return previewImageUrl;
    }

    public void setPreviewImageUrl(String previewImageUrl) {
        this.previewImageUrl = previewImageUrl;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}