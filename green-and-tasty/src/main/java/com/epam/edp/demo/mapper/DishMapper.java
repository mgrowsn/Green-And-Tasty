package com.epam.edp.demo.mapper;

import com.epam.edp.demo.dto_response.DishDetailDto;
import com.epam.edp.demo.dto_response.DishDto;
import com.epam.edp.demo.dto_response.DishListResponse;

import com.epam.edp.demo.model.Dishes;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class DishMapper {

    private static final String AVAILABLE_STATE = "Available";
    private static final String ON_STOP_STATE = "On stop";

    /**
     * Maps a Dish entity to a simplified DishDto for list views
     */
    public DishDto mapToDto(Dishes dish) {
        if (dish == null) {
            return null;
        }

        DishDto dto = new DishDto();
        dto.setId(dish.getDishId());
        dto.setName(dish.getDishName());
        dto.setPreviewImageUrl(dish.getImageUrl());
        dto.setPrice(dish.getPrice());
        dto.setState(AVAILABLE_STATE.equalsIgnoreCase(dish.getState()) ? AVAILABLE_STATE : ON_STOP_STATE);
        dto.setWeight(dish.getWeight());

        return dto;
    }

    /**
     * Maps a Dish entity to a detailed DishDetailDto for single item view
     */
    public DishDetailDto mapToDetailDto(Dishes dish) {
        if (dish == null) {
            return null;
        }

        DishDetailDto dto = new DishDetailDto();
        dto.setId(dish.getDishId());
        dto.setName(dish.getDishName());
        dto.setDescription(dish.getDishDescription());
        dto.setImageUrl(dish.getImageUrl());
        dto.setPrice(dish.getPrice());
        dto.setWeight(dish.getWeight());
        dto.setCalories(dish.getCalories());
        dto.setProteins(dish.getProteins());
        dto.setFats(dish.getFats());
        dto.setCarbohydrates(dish.getCarbohydrates());
        dto.setVitamins(dish.getVitamins());
        dto.setState(AVAILABLE_STATE.equalsIgnoreCase(dish.getState()) ? AVAILABLE_STATE : ON_STOP_STATE);
        dto.setPopularity(parseFrequency(dish.getDishFrequency()));

        return dto;
    }

    /**
     * Maps a list of Dish entities to a DishListResponse
     */
    public DishListResponse mapToDishListResponse(List<Dishes> dishes) {
        if (dishes == null) {
            return new DishListResponse();
        }

        List<DishDto> dishDtos = dishes.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        DishListResponse response = new DishListResponse();
        response.setContent(dishDtos);

        return response;
    }

    /**
     * Helper method to parse dish frequency from string to int
     */
    private int parseFrequency(String frequency) {
        if (frequency == null || frequency.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(frequency);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}