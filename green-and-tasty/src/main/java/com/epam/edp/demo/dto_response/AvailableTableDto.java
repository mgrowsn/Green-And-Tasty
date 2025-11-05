package com.epam.edp.demo.dto_response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailableTableDto {
    private String locationId;
    private String locationAddress;
    private String tableNumber;
    private String capacity;
    private List<String> availableSlots;
}