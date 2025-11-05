package com.epam.edp.demo.service;

import com.epam.edp.demo.dto_response.TableListResponse;
import java.util.Map;

public interface TableService {
    /**
     * Find available tables based on query parameters
     * @param queryParams Map of query parameters (locationId, date, time, guests)
     * @return List of available tables with their time slots
     */
    TableListResponse findAvailableTables(Map<String, String> queryParams);

    /**
     * Check if a location exists by ID
     * @param locationId The location ID to check
     * @return true if the location exists, false otherwise
     */
    boolean isLocationExists(String locationId);
}