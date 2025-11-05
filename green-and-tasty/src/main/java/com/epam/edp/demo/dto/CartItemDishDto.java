package com.epam.edp.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItemDishDto {
    private String dishId;
    private String dishName;
    private String dishDescription;
    private String price;
    private String imageUrl;
    private String dishType;
    private String calories;
    private String proteins;
    private String carbohydrates;
    private String fats;
}