package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.CartItemDishDto;
import java.util.List;

public interface CartDishService {
    /**
     * Get available dishes for a specific reservation
     */
    List<CartItemDishDto> getAvailableDishesForReservation(String reservationId);
}