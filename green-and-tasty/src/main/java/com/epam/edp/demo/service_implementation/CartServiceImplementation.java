package com.epam.edp.demo.service_implementation;

import com.epam.edp.demo.dto.CartDto;
import com.epam.edp.demo.dto.OrderDto;
import com.epam.edp.demo.dto.Slot;
import com.epam.edp.demo.dto.TimeSlot;
import com.epam.edp.demo.exception.BadRequestException;
import com.epam.edp.demo.mapper.MapperfordtoTransfer;
import com.epam.edp.demo.model.Carts;
import com.epam.edp.demo.model.Dishes;
import com.epam.edp.demo.model.Locations;
import com.epam.edp.demo.model.Orders;
import com.epam.edp.demo.model.Reservations;
import com.epam.edp.demo.repository.*;
import com.epam.edp.demo.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CartServiceImplementation implements CartService {

    private final CartRepository cartRepository;

    private final CartDishRepository dishRepository;

    private final CustomerReservationRepository reservationRepository;

    private final OrderRepository orderRepository;

    private final SelectOptionsLocationRepository locationRepository;

    private final MapperfordtoTransfer mapper;

    @Override
    public void addDishToCart(String reservationId, String dishId, String userEmail) {
        // Verify reservation exists and belongs to user
        Reservations reservation = reservationRepository.getBookingById(reservationId);

        // Verify dish exists
        Optional<Dishes> dish = dishRepository.findById(dishId);

        if (dish.isEmpty()) {
            throw new BadRequestException("Dish not found");
        }

        // Get or create cart
        Optional<Carts> existingCart = cartRepository.findByCustomerEmailAndReservationId(userEmail, reservationId);

        Carts cart;
        if (existingCart.isPresent()) {
            cart = existingCart.get();
        } else {
            cart = new Carts();
            cart.setOrderId(UUID.randomUUID().toString());
            cart.setCustomerEmail(userEmail);
            cart.setReservationId(reservationId);
            cart.setDate(reservation.getDate());
            cart.setTimeSlot(reservation.getSlotId());
            cart.setLocationId(reservation.getLocationId());

            // Get location address
            Locations location = locationRepository.getLocationById(reservation.getLocationId());
            if (location != null) {
                cart.setAddress(location.getAddress());
            }

            cart.setState("DRAFT");
            cart.setOrderItems(new ArrayList<>());
        }

        // Check if dish already exists in cart
        boolean dishFound = false;
        if (cart.getOrderItems() != null) {
            for (Map<String, String> item : cart.getOrderItems()) {
                if (item.get("dishId").equals(dishId)) {
                    // Increment quantity
                    int quantity = Integer.parseInt(item.get("quantity")) + 1;
                    item.put("quantity", String.valueOf(quantity));
                    dishFound = true;
                    break;
                }
            }
        }

        // If dish not found in cart, add it
        if (!dishFound) {
            Map<String, String> newItem = new HashMap<>();
            newItem.put("dishId", dishId);
            newItem.put("quantity", "1");

            if (cart.getOrderItems() == null) {
                cart.setOrderItems(new ArrayList<>());
            }
            cart.getOrderItems().add(newItem);
        }

        // Save cart
        cartRepository.save(cart);
    }

    @Override
    public CartDto getCart(String userEmail) {
        // Get all carts for user
        List<Carts> carts = cartRepository.findByCustomerEmail(userEmail);

        if (carts.isEmpty()) {
            return new CartDto();
        }

        // Map to DTO
        return mapper.toCartDTO(carts);
    }

    @Override
    public OrderDto submitOrder(String getReservationId, String userEmail) {
        // Get cart for reservation
        Optional<Carts> cart = cartRepository.findByCustomerEmailAndReservationId(
                userEmail, getReservationId);

        if (cart.isEmpty()) {
            throw new BadRequestException("Cart not found for this reservation");
        }

        if (cart.get().getOrderItems() == null || cart.get().getOrderItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        // Get reservation
        Reservations reservation = reservationRepository.getBookingById(getReservationId);
        if (reservation == null) {
            throw new BadRequestException("Reservation not found");
        }

        // Get the actual time slot from the slot ID
        Slot slotHelper = new Slot();
        TimeSlot timeSlot = slotHelper.getSlotById(reservation.getSlotId());
        String formattedTimeSlot = timeSlot != null ?
                timeSlot.getStartTime() + " - " + timeSlot.getEndTime() :
                reservation.getSlotId();

        // Get location address if not already set in cart
        String address = cart.get().getAddress();
        if (address == null || address.isEmpty()) {
            Locations location = locationRepository.getLocationById(reservation.getLocationId());
            if (location != null) {
                address = location.getAddress();
            }
        }

        // Create order from cart
        Orders order = new Orders();
        order.setOrderId(UUID.randomUUID().toString());
        order.setCustomerEmail(userEmail);
        order.setReservationId(getReservationId);
        order.setDate(cart.get().getDate());
        order.setTimeSlot(formattedTimeSlot);  // Use formatted time slot
        order.setLocationId(cart.get().getLocationId());
        order.setState("SUBMITTED");
        order.setDishItems(cart.get().getOrderItems());
        order.setAddress(address);  // Set address

        // Save order
        Orders savedOrder = orderRepository.save(order);

        // Update reservation with preOrderId
        reservation.setPreOrderId(savedOrder.getOrderId());
        reservationRepository.updateBooking(reservation);

        // Delete cart
        cartRepository.delete(cart.get());

        // Return response
        return mapper.toOrderDTO(savedOrder);
    }
}