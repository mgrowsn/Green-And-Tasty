package com.epam.edp.demo.mapper;

import com.epam.edp.demo.dto.*;
import com.epam.edp.demo.model.*;
import com.epam.edp.demo.repository.DishRepository;
import com.epam.edp.demo.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MapperfordtoTransfer {


    private final DishRepository dishRepository;

    private final LocationRepository locationRepository;

    /**
     * Converts a Locations entity to a LocationDTO
     *
     * @param location The location entity
     * @return A LocationDTO with id and address
     */
    public SelectOptionsLocationDto toLocationDTO(Locations location) {
        return new SelectOptionsLocationDto(location.getLocationId(), location.getAddress());
    }

    /**
     * Converts a Dishes entity to a DishDTO
     *
     * @param dish The dish entity
     * @return A DishDTO with dish details
     */
    public CartItemDishDto toDishDTO(Dishes dish) {
        return new CartItemDishDto(
                dish.getDishId(),
                dish.getDishName(),
                dish.getDishDescription(),
                dish.getPrice(),
                dish.getImageUrl(),
                dish.getDishType(),
                dish.getCalories(),
                dish.getProteins(),
                dish.getCarbohydrates(),
                dish.getFats()
        );
    }

    /**
     * Safely parse a price string to a double, removing any non-numeric characters
     * except for the decimal point
     *
     * @param priceStr The price string to parse
     * @return The parsed double value
     */
    private double parsePrice(String priceStr) {
        if (priceStr == null || priceStr.isEmpty()) {
            return 0.0;
        }

        // Remove all non-numeric characters except for the decimal point
        String cleanedPrice = priceStr.replaceAll("[^0-9.]", "");
        try {
            return Double.parseDouble(cleanedPrice);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /**
     * Converts a list of Carts to a CartDto
     *
     * @param carts List of cart entities
     * @return A CartDto with items and total amount
     */
    public CartDto toCartDTO(List<Carts> carts) {
        List<CartItemDto> items = new ArrayList<>();
        double totalAmount = 0.0;

        for (Carts cart : carts) {
            if (cart.getOrderItems() != null) {
                String locationAddress = getLocationAddress(cart.getLocationId());

                for (Map<String, String> item : cart.getOrderItems()) {
                    String dishId = item.get("dishId");
                    int quantity = Integer.parseInt(item.get("quantity"));

                    // Get dish details
                    Optional<Dishes> dishOpt = Optional.ofNullable(dishRepository.getDishById(dishId));
                    if (dishOpt.isPresent()) {
                        Dishes dish = dishOpt.get();
                        double price = parsePrice(dish.getPrice());
                        totalAmount += price * quantity;

                        items.add(new CartItemDto(
                                dishId,
                                dish.getDishName(),
                                quantity,
                                price,
                                dish.getImageUrl(),
                                cart.getReservationId(),
                                cart.getDate(),
                                cart.getTimeSlot(),
                                cart.getLocationId(),
                                locationAddress
                        ));
                    }
                }
            }
        }

        return new CartDto(items, totalAmount);
    }

    /**
     * Converts an Orders entity to an OrderDto
     *
     * @param order The order entity
     * @return An OrderDto with order details
     */
    public OrderDto toOrderDTO(Orders order) {
        List<CartItemDto> items = new ArrayList<>();
        String locationAddress = getLocationAddress(order.getLocationId());

        if (order.getDishItems() != null) {
            for (Map<String, String> item : order.getDishItems()) {
                String dishId = item.get("dishId");
                int quantity = Integer.parseInt(item.get("quantity"));

                // Get dish details
                Optional<Dishes> dishOpt = Optional.ofNullable(dishRepository.getDishById(dishId));
                if (dishOpt.isPresent()) {
                    Dishes dish = dishOpt.get();
                    double price = parsePrice(dish.getPrice());

                    items.add(new CartItemDto(
                            dishId,
                            dish.getDishName(),
                            quantity,
                            price,
                            dish.getImageUrl(),
                            order.getReservationId(),
                            order.getDate(),
                            order.getTimeSlot(),
                            order.getLocationId(),
                            locationAddress
                    ));
                }
            }
        }

        return new OrderDto(
                order.getOrderId(),
                order.getState(),
                items,
                order.getReservationId(),
                order.getDate(),
                order.getTimeSlot()
        );
    }

    /**
     * Helper method to get location address
     *
     * @param locationId The location ID
     * @return The address of the location
     */
    private String getLocationAddress(String locationId) {
        Locations location = locationRepository.getLocationById(locationId);
        return location != null ? location.getAddress() : "";
    }
}