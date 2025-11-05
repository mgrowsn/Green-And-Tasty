package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.SelectOptionsLocationDto;
import com.epam.edp.demo.dto_response.*;
import com.epam.edp.demo.exception.BadRequestException;
import com.epam.edp.demo.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Controller for all public endpoints that do not require authentication.
 */
@Tag(name = "Open APIs", description = "All the Open APIs that do not require authentication")
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class OpenController {

    private final LocationService locationService;
    private final PopularDishesService popularDishesService;
    private final GetLocationFeedbacksService feedbackService;
    private final DishService dishService;
    private final TableService tableService;
    private final LocationServiceM locationServiceM;

    @Operation(
            summary = "Fetch all restaurant locations",
            description = "Fetches all restaurant locations with their IDs and addresses."
    )
    @GetMapping("/location/select-options")
    public ResponseEntity<List<SelectOptionsLocationDto>> getLocationOptions() {
        List<SelectOptionsLocationDto> locations = locationService.getAllLocations();
        return ResponseEntity.ok(locations);
    }

    @Operation(
            summary = "Fetch popular dishes",
            description = "Fetches a list of popular dishes across all locations."
    )
    @GetMapping("/dishes/popular")
    public ResponseEntity<List<PopularDishesResponse>> getPopularDishes() {
        List<PopularDishesResponse> popularDishes = popularDishesService.getPopularDishes();
        return ResponseEntity.ok(popularDishes);
    }

    @Operation(
            summary = "Fetch feedback for a location",
            description = "Fetches feedback for a specific location. Supports optional filtering by feedback type, pagination, and sorting."
    )
    @GetMapping("/locations/{locationId}/feedbacks")
    public ResponseEntity<?> getLocationFeedbacks(
            @PathVariable String locationId,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        try {
            List<String> sortList = (sort != null && !sort.isEmpty())
                    ? Arrays.asList(sort.split(","))
                    : Collections.emptyList();

            FeedbackPageResponse response = feedbackService.getFeedbackByLocationAndType(locationId, type, page, size, sortList);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException(e.getMessage());
        } catch (IllegalStateException e) {
            throw new BadRequestException("Invalid page number: " + page);
        } catch (Exception e) {
            log.error("Unexpected error retrieving feedback for location: {}", locationId, e);
            return ResponseEntity.internalServerError().body("Unexpected error: " + e.getMessage());
        }
    }

    @Operation(
            summary = "Fetch all dishes",
            description = "Fetches all dishes with optional filtering by dish type and sorting."
    )
    @GetMapping("/dishes")
    public ResponseEntity<?> getDishes(
            @RequestParam(required = false) String dishType,
            @RequestParam(required = false) String sort) {
        try {
            log.info("Fetching dishes with query params: dishType={}, sort={}", dishType, sort);

            Map<String, String> queryParams = new HashMap<>();
            if (dishType != null) queryParams.put("dishType", dishType);
            if (sort != null) queryParams.put("sort", sort);

            DishListResponse dishes = dishService.getAllDishes(queryParams);

            return ResponseEntity.ok(dishes);
        } catch (IllegalArgumentException e) {
            log.warn("Invalid request parameter: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error fetching dishes", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error retrieving dishes: " + e.getMessage()));
        }
    }

    @Operation(
            summary = "Fetch a dish by ID",
            description = "Fetches the details of a specific dish by its ID."
    )
    @GetMapping("/dishes/{id}")
    public ResponseEntity<?> getDishById(@PathVariable String id) {
        try {
            log.info("Fetching dish by ID: {}", id);
            DishDetailDto dish = dishService.getDishById(id);
            if (dish == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Dish not found with ID: " + id));
            }
            return ResponseEntity.ok(dish);
        } catch (Exception e) {
            log.error("Error fetching dish by ID", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error retrieving dish: " + e.getMessage()));
        }
    }

    @Operation(
            summary = "Fetch available tables",
            description = "Fetches available tables based on location, date, time, and number of guests."
    )
    @GetMapping("/bookings/tables")
    public ResponseEntity<?> getAvailableTables(
            @RequestParam(required = false) String locationId,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String time,
            @RequestParam(required = false) Integer guests) {
        try {
            log.info("Fetching available tables with query params: locationId={}, date={}, time={}, guests={}",
                    locationId, date, time, guests);

            Map<String, String> queryParams = new HashMap<>();
            if (locationId != null) queryParams.put("locationId", locationId);
            if (date != null) queryParams.put("date", date);
            if (time != null) queryParams.put("time", time);
            if (guests != null) queryParams.put("guests", guests.toString());

            TableListResponse tables = tableService.findAvailableTables(queryParams);

            return ResponseEntity.ok(tables);
        } catch (IllegalArgumentException e) {
            log.warn("Invalid request parameter: {}", e.getMessage());
            throw new BadRequestException(e.getMessage());
        } catch (Exception e) {
            log.error("Error fetching available tables", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error retrieving tables: " + e.getMessage()));
        }
    }

    @GetMapping("/locations")
    public ResponseEntity<List<Location>> getAllLocations() {
        log.info("getAllLocations");
        return new ResponseEntity<>(locationServiceM.getAllLocations(),HttpStatus.OK);
    }

    @GetMapping("/locations/{locationId}/speciality-dishes")
    public ResponseEntity<List<SpecialityDishes>> getSpecialityDishes(@PathVariable String locationId) {
        return new ResponseEntity<>(locationServiceM.getSpecialityDishes(locationId),HttpStatus.OK);
    }
}