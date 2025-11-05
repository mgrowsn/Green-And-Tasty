package com.epam.edp.demo.repository;

import com.epam.edp.demo.dto_response.Location;
import com.epam.edp.demo.dto_response.SpecialityDishes;
import com.epam.edp.demo.model.Dishes;
import com.epam.edp.demo.model.Locations;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class LocationRepositoryM {
    @Value("${Locations-Table}")
    private String restaurantTable;
    @Value("${Dishes-Table}")
    private String dishesTable;

    private final DynamoDbEnhancedClient enhancedClient;
    private final Logger LOG = LoggerFactory.getLogger(LocationRepository.class);

    public List<Location> findAll() {
        DynamoDbTable<Locations> table = enhancedClient.table(restaurantTable, TableSchema.fromBean(Locations.class));
        List<Locations> locations = table.scan().items().stream().toList();
        List<Location> passingLocations = new ArrayList<>();
        for (Locations location : locations) {
            passingLocations.add(mapItemToLocation(location));
        }
        return passingLocations;
    }

    public Location mapItemToLocation(Locations item) {
        return new Location(

                item.getLocationId(),
                item.getAddress(),
                item.getDescription(),
                item.getTotalCapacity(),
                item.getAverageOccupancy(),
                item.getImageUrl(),
                item.getRating()
        );
    }

    public List<SpecialityDishes> findSpecialityDishes(String locationId) {
        List<SpecialityDishes> specialityDishes = new ArrayList<>();

        DynamoDbTable<Locations> locationTable = enhancedClient.table(restaurantTable,
                TableSchema.fromBean(Locations.class));
        Locations location = locationTable.getItem(r -> r.key(k -> k.partitionValue(locationId)));

        if (location != null && location.getListOfDishes() != null) {
            LOG.info("List of dishes found");
            List<String> dishIds = location.getListOfDishes();
            LOG.info(dishIds.toString());

            DynamoDbTable<Dishes> dishTable = enhancedClient.table(dishesTable, TableSchema.fromBean(Dishes.class));

            for (String dishId : dishIds) {
                LOG.info("Dish ID: {}", dishId);
                Dishes dish = dishTable.getItem(r -> r.key(k -> k.partitionValue(dishId)));
                if (dish != null) {
                    specialityDishes.add(mapItemToSpecialityDishes(dish));
                }
            }
        }

        return specialityDishes;
    }

    public SpecialityDishes mapItemToSpecialityDishes(Dishes item) {
        SpecialityDishes specialityDishes = new SpecialityDishes();
        specialityDishes.setName(item.getDishName());
        specialityDishes.setWeight(item.getWeight());
        specialityDishes.setImageUrl(item.getImageUrl());
        specialityDishes.setPrice(item.getPrice());

        return specialityDishes;
    }


    public Optional<Location> findLocationById(String locationId) {
        try {
            DynamoDbTable<Locations> table = enhancedClient.table(restaurantTable,
                    TableSchema.fromBean(Locations.class));
            Locations item = table.getItem(r -> r.key(k -> k.partitionValue(locationId)));
            if (item != null) {
                return Optional.of(mapItemToLocation(item));
            } else {
                return Optional.empty();
            }
        } catch (Exception e) {
            LOG.error("Error finding location by ID: {}", e.getMessage());
            throw new RuntimeException(Optional.empty().toString());
        }
    }

}
