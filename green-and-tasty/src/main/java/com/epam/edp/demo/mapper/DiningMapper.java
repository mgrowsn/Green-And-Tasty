package com.epam.edp.demo.mapper;

import com.epam.edp.demo.dto_response.AvailableTableDto;
import com.epam.edp.demo.model.Dinings;
import com.epam.edp.demo.model.Locations;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DiningMapper {

    /**
     * Maps a dining table entity to an available table DTO
     *
     * @param dining The dining table entity
     * @param location The location entity associated with the dining table
     * @param availableSlots List of available time slots for the table
     * @return AvailableTableDto with the mapped data
     */
    public AvailableTableDto toAvailableTableDto(Dinings dining, Locations location, List<String> availableSlots) {
        if (dining == null) {
            return null;
        }

        AvailableTableDto dto = new AvailableTableDto();
        dto.setLocationId(dining.getLocationId());
        dto.setLocationAddress(location != null ? location.getAddress() : null);
        dto.setTableNumber(dining.getTableNumber());
        dto.setCapacity(dining.getCapacity());
        dto.setAvailableSlots(availableSlots);

        return dto;
    }
}