package com.epam.edp.demo.service_implementation;

import com.epam.edp.demo.dto.SelectOptionsLocationDto;
import com.epam.edp.demo.mapper.MapperfordtoTransfer;
import com.epam.edp.demo.model.Locations;
import com.epam.edp.demo.repository.LocationRepository;
import com.epam.edp.demo.service.LocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class LocationServiceImplementation implements LocationService {


    private final LocationRepository locationRepository;
    private final MapperfordtoTransfer mapper;

    @Override
    public List<SelectOptionsLocationDto> getAllLocations() {
        List<Locations> locations = locationRepository.getAllLocations();

        // Map each Location entity to a LocationDTO
        return locations.stream()
                .map(mapper::toLocationDTO)
                .toList();
    }
}