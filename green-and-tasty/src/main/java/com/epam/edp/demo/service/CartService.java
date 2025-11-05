package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.CartDto;
import com.epam.edp.demo.dto.OrderDto;

public interface CartService {
    /**
     * Add a dish to the user's cart
     */
    void addDishToCart(String reservationId, String dishId, String userEmail);

    /**
     * Get the user's current cart
     */
    CartDto getCart(String userEmail);

    /**
     * Submit the order from the cart
     */
    OrderDto submitOrder(String getReservationId, String userEmail);
}