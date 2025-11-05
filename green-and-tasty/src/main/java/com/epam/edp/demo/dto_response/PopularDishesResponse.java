package com.epam.edp.demo.dto_response;
import lombok.Data;

@Data
public class PopularDishesResponse {

    private String dishName;
    private String imageUrl;
    private String price;
    private String weight;

    public PopularDishesResponse(String dishName, String price, String weight, String imageUrl) {
        this.dishName = dishName;
        this.price = price;
        this.weight = weight;
        this.imageUrl = imageUrl;
    }
}
