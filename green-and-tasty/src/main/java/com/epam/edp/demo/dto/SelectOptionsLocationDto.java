package com.epam.edp.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Data Transfer Object (DTO) for locations.
 * Ensures that only `locationId` and `address` are exposed in the API response.
 */
@Data
@AllArgsConstructor
public class SelectOptionsLocationDto {
    private final String id;
    private final String address;
}