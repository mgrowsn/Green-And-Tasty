package com.epam.edp.demo.service;

import com.epam.edp.demo.dto_response.Location;
import com.epam.edp.demo.dto_response.SpecialityDishes;
import com.epam.edp.demo.exception.ResourceNotFoundException;
import com.epam.edp.demo.repository.LocationRepository;
import com.epam.edp.demo.repository.LocationRepositoryM;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class LocationServiceM {
    private final LocationRepositoryM locationRepository;
    private static final Logger LOG = LoggerFactory.getLogger(LocationService.class);

    @Autowired
    public LocationServiceM(LocationRepositoryM locationRepository) {
        this.locationRepository = locationRepository;
    }

    public List<Location> getAllLocations() {
        List<Location> locations=locationRepository.findAll();
        if (locations.isEmpty()) {
            throw new ResourceNotFoundException("Locations are not available.");
        }
        return locations;
    }

    public boolean locationExists(String locationId) {
        return locationRepository.findLocationById(locationId).isPresent();
    }

    public List<SpecialityDishes> getSpecialityDishes(String locationId) {
        boolean locationExists = locationExists(locationId);

        if (!locationExists) {
            throw new ResourceNotFoundException("Invalid location ID");
        }
        return locationRepository.findSpecialityDishes(locationId);
    }
}
