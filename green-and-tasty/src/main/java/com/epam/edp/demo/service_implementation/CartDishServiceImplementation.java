package com.epam.edp.demo.service_implementation;

import com.epam.edp.demo.dto.CartItemDishDto;
import com.epam.edp.demo.exception.BadRequestException;
import com.epam.edp.demo.mapper.MapperfordtoTransfer;
import com.epam.edp.demo.model.Dishes;
import com.epam.edp.demo.model.Reservations;
import com.epam.edp.demo.repository.CartDishRepository;
import com.epam.edp.demo.repository.ReservationRepository;
import com.epam.edp.demo.service.CartDishService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartDishServiceImplementation implements CartDishService {

    private final CartDishRepository dishRepository;


    private final ReservationRepository reservationRepository;


    private final MapperfordtoTransfer mapper;

    @Override
    public List<CartItemDishDto> getAvailableDishesForReservation(String reservationId) {
        // Verify reservation exists
        Optional<Reservations> reservation = reservationRepository.findById(reservationId);
        if (reservation.isEmpty()) {
            throw new BadRequestException("Reservation not found");
        }

        // Get available dishes for this location
        String locationId = reservation.get().getLocationId();
        List<Dishes> dishes = dishRepository.findByLocationId(locationId);

        // Map to DTOs
        return dishes.stream()
                .map(mapper::toDishDTO)
                .toList();
    }
}