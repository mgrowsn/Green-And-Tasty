package com.epam.edp.demo.service_implementation;

import com.epam.edp.demo.dto_response.DishDetailDto;
import com.epam.edp.demo.dto_response.DishListResponse;
import com.epam.edp.demo.mapper.DishMapper;
import com.epam.edp.demo.model.Dishes;
import com.epam.edp.demo.repository.DishRepository;
import com.epam.edp.demo.service.DishService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;

@Service
public class DishServiceImplementation implements DishService {
    private static final Logger log = LoggerFactory.getLogger(DishServiceImplementation.class);
    private static final String REGEX_NON_NUMERIC = "[^\\d.]";
    private static final String DISHTYPE_PARAM = "dishtype";
    private static final String SORT_PARAM = "sort";

    private static final Set<String> VALID_SORT_VALUES = Set.of(
            "popularity,asc", "popularity,desc",
            "price,asc", "price,desc",
            "calories,asc", "calories,desc",
            "popularity ascending", "popularity descending",
            "price ascending", "price descending",
            "calories ascending", "calories descending",
            "low calorie", "high calorie"
    );

    private final DishRepository dishRepository;
    private final DishMapper dishMapper;

    @Autowired
    public DishServiceImplementation(DishRepository dishRepository, DishMapper dishMapper) {
        this.dishRepository = dishRepository;
        this.dishMapper = dishMapper;
        log.info("DishService initialized");
    }

    /**
     * Get all dishes with simplified information for list view.
     * Handles filtering and sorting based on query parameters.
     *
     * @param queryParams Query parameters for filtering and sorting.
     * @return List of simplified dish responses.
     */
    @Override
    public DishListResponse getAllDishes(Map<String, String> queryParams) {
        log.info("Getting simplified dishes with query params: {}", queryParams);

        // Validate query parameters
        Map<String, String> validatedParams = validateQueryParams(queryParams);

        // Get filtered and sorted dishes
        List<Dishes> dishes = getFilteredAndSortedDishes(validatedParams);

        // Convert to DTO using mapper
        return dishMapper.mapToDishListResponse(dishes);
    }

    /**
     * Get dish by ID with detailed information.
     *
     * @param id Dish ID.
     * @return Detailed dish response.
     */
    @Override
    public DishDetailDto getDishById(String id) {
        log.info("Getting dish by ID: {}", id);

        // Trim the ID to handle any extra spaces
        String trimmedId = id != null ? id.trim() : null;

        if (trimmedId == null || trimmedId.isEmpty()) {
            log.warn("Empty dish ID provided");
            return null;
        }

        Dishes dish = dishRepository.getDishById(trimmedId);
        return dishMapper.mapToDetailDto(dish);
    }

    /**
     * Validates query parameters for filtering and sorting.
     *
     * @param queryParams Query parameters to validate.
     * @return Validated query parameters.
     */
    private Map<String, String> validateQueryParams(Map<String, String> queryParams) {
        Map<String, String> validatedParams = new HashMap<>();

        if (queryParams == null || queryParams.isEmpty()) {
            return validatedParams; // No parameters to validate
        }

        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            String paramName = entry.getKey();
            String paramValue = entry.getValue();

            // Check for empty parameter values
            if (paramValue == null || paramValue.trim().isEmpty()) {
                throw new IllegalArgumentException("Empty value for parameter: " + paramName);
            }

            // Normalize parameter name and value
            String normalizedParamName = paramName.trim().toLowerCase();
            String normalizedParamValue = paramValue.trim();

            // Validate sort parameter values
            if (normalizedParamName.equals(SORT_PARAM)) {
                String normalizedSortValue = normalizedParamValue.toLowerCase();
                if (!VALID_SORT_VALUES.contains(normalizedSortValue)) {
                    throw new IllegalArgumentException("Invalid sort value: " + paramValue +
                            ". Valid values are: Popularity Ascending, Popularity Descending, " +
                            "Price Ascending, Price Descending, Calories Ascending, Calories Descending, " +
                            "Low Calorie, High Calorie");
                }
                validatedParams.put(normalizedParamName, normalizedSortValue);
            } else {
                // Store other parameters with their original values (but trimmed)
                validatedParams.put(normalizedParamName, normalizedParamValue);
            }
        }

        return validatedParams;
    }

    /**
     * Helper method to get filtered and sorted dishes with edge case handling.
     */
    private List<Dishes> getFilteredAndSortedDishes(Map<String, String> queryParams) {
        try {
            // Handle null queryParams
            if (queryParams == null || queryParams.isEmpty()) {
                log.info("No query parameters provided, returning all dishes");
                return dishRepository.getAllDishes();
            }

            // Get dishes filtered by type
            List<Dishes> dishes = getDishesByType(queryParams);

            // Apply sorting if specified
            String sortParam = findParameterCaseInsensitive(queryParams, SORT_PARAM);
            if (sortParam != null && !sortParam.trim().isEmpty()) {
                dishes = sortDishes(dishes, sortParam.trim());
            }

            return dishes;
        } catch (Exception e) {
            log.error("Error while filtering and sorting dishes: {}", e.getMessage(), e);
            // Return empty list on error
            return Collections.emptyList();
        }
    }

    /**
     * Get dishes filtered by type if specified in query params.
     */
    private List<Dishes> getDishesByType(Map<String, String> queryParams) {
        String dishType = findParameterCaseInsensitive(queryParams, DISHTYPE_PARAM);

        if (dishType != null && !dishType.trim().isEmpty()) {
            log.info("Filtering dishes by type: '{}'", dishType);
            return dishRepository.getDishesByType(dishType);
        } else {
            log.info("No dish type filter specified, retrieving all dishes");
            return dishRepository.getAllDishes();
        }
    }

    /**
     * Find parameter in map case-insensitively.
     */
    private String findParameterCaseInsensitive(Map<String, String> params, String paramName) {
        if (params == null || paramName == null) {
            return null;
        }

        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (paramName.equalsIgnoreCase(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    /**
     * Sort dishes based on sort parameter with edge case handling.
     */
    private List<Dishes> sortDishes(List<Dishes> dishes, String sortParam) {
        if (dishes == null || dishes.isEmpty() || sortParam == null || sortParam.isEmpty()) {
            log.warn("Cannot sort empty/null dish list or with empty/null sort parameter");
            return dishes;
        }

        log.info("Sorting dishes by: '{}'", sortParam);

        try {
            // Normalize sort parameter by trimming and converting to lowercase
            String normalizedSortParam = sortParam.trim().toLowerCase();

            // Select and apply the appropriate sorting strategy
            return applySortingStrategy(dishes, normalizedSortParam);
        } catch (Exception e) {
            log.error("Error while sorting dishes: {}", e.getMessage(), e);
            return dishes;
        }
    }

    /**
     * Apply the appropriate sorting strategy based on the parameter.
     */
    private List<Dishes> applySortingStrategy(List<Dishes> dishes, String normalizedSortParam) {
        // Popularity sorting
        if (normalizedSortParam.equals("popularity,asc") || normalizedSortParam.equals("popularity ascending")) {
            return sortByPopularity(dishes, false);
        }
        if (normalizedSortParam.equals("popularity,desc") || normalizedSortParam.equals("popularity descending")) {
            return sortByPopularity(dishes, true);
        }

        // Price sorting
        if (normalizedSortParam.equals("price,asc") || normalizedSortParam.equals("price ascending")) {
            return sortByPrice(dishes, false);
        }
        if (normalizedSortParam.equals("price,desc") || normalizedSortParam.equals("price descending")) {
            return sortByPrice(dishes, true);
        }

        // Calorie sorting
        if (normalizedSortParam.equals("calories,asc") || normalizedSortParam.equals("calories ascending") ||
                normalizedSortParam.equals("low calorie")) {
            return sortByCalories(dishes, false);
        }
        if (normalizedSortParam.equals("calories,desc") || normalizedSortParam.equals("calories descending") ||
                normalizedSortParam.equals("high calorie")) {
            return sortByCalories(dishes, true);
        }

        log.warn("Invalid sort parameter: '{}', returning unsorted dishes", normalizedSortParam);
        return dishes;
    }

    // Sorting implementation methods (unchanged)
    private List<Dishes> sortByPopularity(List<Dishes> dishes, boolean descending) {
        return dishes.stream()
                .sorted(Comparator.comparingInt(dish -> {
                    try {
                        String frequency = dish.getDishFrequency();
                        int value = frequency != null ? Integer.parseInt(frequency) : 0;
                        return descending ? -value : value;
                    } catch (Exception e) {
                        log.warn("Error while sorting dishes: {}", e.getMessage());
                        return 0;
                    }
                }))
                .toList();
    }

    private List<Dishes> sortByPrice(List<Dishes> dishes, boolean descending) {
        Function<Dishes, Double> priceExtractor = dish -> {
            try {
                String priceStr = dish.getPrice();
                if (priceStr == null || priceStr.isEmpty()) {
                    return 0.0;
                }
                priceStr = priceStr.replaceAll(REGEX_NON_NUMERIC, "");
                return Double.parseDouble(priceStr);
            } catch (Exception e) {
                log.warn("Failed to parse dish frequency: {}", e.getMessage());
                return 0.0;
            }
        };

        return descending
                ? dishes.stream().sorted(Comparator.comparing(priceExtractor).reversed()).toList()
                : dishes.stream().sorted(Comparator.comparing(priceExtractor)).toList();
    }

    private List<Dishes> sortByCalories(List<Dishes> dishes, boolean descending) {
        return dishes.stream()
                .sorted(Comparator.comparingInt(dish -> {
                    try {
                        String caloriesStr = dish.getCalories();
                        if (caloriesStr == null || caloriesStr.isEmpty()) {
                            return descending ? Integer.MIN_VALUE : Integer.MAX_VALUE;
                        }
                        String numericPart = caloriesStr.replaceAll("\\D", "");
                        return descending ? -Integer.parseInt(numericPart) : Integer.parseInt(numericPart);
                    } catch (Exception e) {
                        log.warn("Exception while sorting dishes: {}", e.getMessage());
                        return descending ? Integer.MIN_VALUE : Integer.MAX_VALUE;
                    }
                }))
                .toList();
    }
}