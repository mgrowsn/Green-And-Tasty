package com.epam.edp.demo.service;

import com.epam.edp.demo.dto_response.PopularDishesResponse;

import java.util.List;

public interface PopularDishesService {
    public List<PopularDishesResponse> getPopularDishes();
}
