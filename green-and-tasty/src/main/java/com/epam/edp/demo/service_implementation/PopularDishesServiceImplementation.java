package com.epam.edp.demo.service_implementation;

import com.epam.edp.demo.dto_response.PopularDishesResponse;
import com.epam.edp.demo.repository.GetPopularDishesRepository;
import com.epam.edp.demo.service.PopularDishesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PopularDishesServiceImplementation implements PopularDishesService
{
    private static final Logger log = LoggerFactory.getLogger(PopularDishesServiceImplementation.class);

    private final GetPopularDishesRepository getPopularDishesRepository;

    public PopularDishesServiceImplementation(GetPopularDishesRepository getPopularDishesRepository) {
        this.getPopularDishesRepository = getPopularDishesRepository;
    }


    @Override
    public List<PopularDishesResponse> getPopularDishes() {
        try {
            log.info("Retrieving popular dishes from DynamoDB");

            // Use a repository method to fetch popular dishes from DynamoDB
            List<PopularDishesResponse> popularDishes = getPopularDishesRepository.getPopularDishes();

            log.info("Successfully retrieved {} popular dishes from DynamoDB", popularDishes.size());
            return popularDishes;

        } catch (Exception e) {
            log.error("Error retrieving popular dishes from DynamoDB", e);
            return new ArrayList<>();
        }
    }

}