package com.epam.edp.demo.service;

import com.epam.edp.demo.dto_response.DishDetailDto;
import com.epam.edp.demo.dto_response.DishListResponse;

import java.util.Map;

public interface DishService {
    /**
     * Get all dishes with simplified information for list view
     * @param queryParams Query parameters for filtering and sorting
     * @return List of simplified dish responses
     */
    DishListResponse getAllDishes(Map<String, String> queryParams);

    /**
     * Get dish by ID with detailed information
     * @param id Dish ID
     * @return Detailed dish response
     */
    DishDetailDto getDishById(String id);
}