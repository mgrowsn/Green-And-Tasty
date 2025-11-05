package com.epam.edp.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItemDto {
    private String dishId;
    private String dishName;
    private int quantity;
    private double price;
    private String imageUrl;
    private String reservationId;
    private String date;
    private String timeSlot;
    private String locationId;
    private String address;
}