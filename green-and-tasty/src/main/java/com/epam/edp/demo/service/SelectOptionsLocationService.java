package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.SelectOptionsLocationDto;
import java.util.List;

public interface SelectOptionsLocationService {
    /**
     * Gets all locations for select options.
     *
     * @return List of location DTOs with id and address
     */
    List<SelectOptionsLocationDto> getAllLocations();
}