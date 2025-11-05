package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto_request.CustomerBookingRequest;
import com.epam.edp.demo.dto_request.CustomerBookingUpdateRequest;
import com.epam.edp.demo.dto_request.CustomerFeedbackRequest;
import com.epam.edp.demo.dto_response.CustomerBookingResponse;
import com.epam.edp.demo.dto_response.CustomerFeedbackResponse;
import com.epam.edp.demo.service.CustomerFeedbackService;
import com.epam.edp.demo.service.CustomerReservationService;
import com.epam.edp.demo.service.security.JWTService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.epam.edp.demo.dto_response.ReservationResponse;
import com.epam.edp.demo.service.GetReservationService;
import com.epam.edp.demo.service.ReservationDeletionService;
import com.epam.edp.demo.dto.*;
import com.epam.edp.demo.service.CartService;
import com.epam.edp.demo.service.CartDishService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;


@Tag(name = "Customer", description = "Customer APIs for managing bookings, feedbacks, reservations, and cart")
@RestController
@RequestMapping("/api/v1/customer")
@RequiredArgsConstructor
public class CustomerController {


    private final CustomerReservationService customerReservationServiceImplementation;
    private final CustomerFeedbackService customerFeedbackServiceImplementation;
    private final JWTService jwtService;
    private final GetReservationService getReservationService;
    private final ReservationDeletionService reservationDeletionService;
    private final CartService cartService;
    private final CartDishService dishService;

    private static final String MESSAGE = "message";

    @Operation(
            summary = "Customer Home",
            description = "Returns a welcome message for the customer.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/")
    public String home() {
        return "Hello Customer";
    }

    @Operation(
            summary = "Create a booking",
            description = "Allows a customer to create a new booking by providing the necessary details.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping("/bookings/client")
    public ResponseEntity<CustomerBookingResponse> createBooking(HttpServletRequest request, @RequestBody CustomerBookingRequest reservationRequest) {
        String token = jwtService.verifyToken(request);
        String username = jwtService.getUsernameFromToken(token);
        return new ResponseEntity<>(customerReservationServiceImplementation.createBooking(reservationRequest, username), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Update a booking",
            description = "Allows a customer to update an existing booking by providing the reservation ID and updated details.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PutMapping("/bookings/client/{reservationId}")
    public ResponseEntity<CustomerBookingResponse> updateBooking(HttpServletRequest request, @RequestBody CustomerBookingUpdateRequest reservationRequest, @PathVariable String reservationId) {
        String token = jwtService.verifyToken(request);
        String username = jwtService.getUsernameFromToken(token);
        return new ResponseEntity<>(customerReservationServiceImplementation.updateBooking(reservationId, reservationRequest, username), HttpStatus.ACCEPTED);
    }

    @Operation(
            summary = "Create feedback",
            description = "Allows a customer to provide feedback for a reservation.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping("/feedbacks")
    public ResponseEntity<Map<String, String>> createFeedbacks(HttpServletRequest request, @RequestBody CustomerFeedbackRequest feedbackRequest) {
        String token = jwtService.verifyToken(request);
        String username = jwtService.getUsernameFromToken(token);
        return new ResponseEntity<>(Map.of(MESSAGE, customerFeedbackServiceImplementation.createFeedback(feedbackRequest, username)), HttpStatus.ACCEPTED);
    }

    @Operation(
            summary = "Update feedback",
            description = "Allows a customer to update their feedback for a reservation.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PutMapping("/feedbacks")
    public ResponseEntity<Map<String, String>> updateFeedbacks(HttpServletRequest request, @RequestBody CustomerFeedbackRequest feedbackRequest) {
        String token = jwtService.verifyToken(request);
        String username = jwtService.getUsernameFromToken(token);
        return new ResponseEntity<>(Map.of(MESSAGE, customerFeedbackServiceImplementation.updateFeedback(feedbackRequest, username)), HttpStatus.ACCEPTED);
    }

    @Operation(
            summary = "Get feedbacks for a reservation",
            description = "Fetches all feedbacks for a specific reservation.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/feedbacks/{reservationId}")
    public ResponseEntity<List<CustomerFeedbackResponse>> getFeedbacks(HttpServletRequest request, @PathVariable String reservationId) {
        String token = jwtService.verifyToken(request);
        String username = jwtService.getUsernameFromToken(token);
        return new ResponseEntity<>(customerFeedbackServiceImplementation.getFeedbacks(reservationId, username), HttpStatus.ACCEPTED);
    }

    @Operation(
            summary = "Get customer email",
            description = "Fetches the email of the currently authenticated customer.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/email")
    public String emailGetter(HttpServletRequest request) {
        String token = jwtService.verifyToken(request);
        return jwtService.getUsernameFromToken(token);
    }

    @Operation(
            summary = "Get available dishes for a reservation",
            description = "Fetches the list of available dishes for a specific reservation.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/reservations/{reservationId}/available-dishes")
    public ResponseEntity<List<CartItemDishDto>> getAvailableDishesForReservation(@PathVariable String reservationId) {
        List<CartItemDishDto> dishes = dishService.getAvailableDishesForReservation(reservationId);
        return new ResponseEntity<>(dishes, HttpStatus.OK);
    }

    @Operation(
            summary = "Add a dish to the cart",
            description = "Allows a customer to add a dish to their cart for a specific reservation.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping("/reservations/{reservationId}/order/{dishId}")
    public ResponseEntity<String> addDishToCart(@PathVariable String reservationId, @PathVariable String dishId, HttpServletRequest request) {
        String token = jwtService.verifyToken(request);
        String email = jwtService.getUsernameFromToken(token);
        cartService.addDishToCart(reservationId, dishId, email);
        return new ResponseEntity<>("Dish added to cart successfully", HttpStatus.OK);
    }

    @Operation(
            summary = "Get user reservations",
            description = "Fetches all reservations for the currently authenticated customer.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/reservations")
    public ResponseEntity<List<ReservationResponse>> getUserReservations(HttpServletRequest request) {
        String token = jwtService.verifyToken(request);
        String email = jwtService.getUsernameFromToken(token);
        return new ResponseEntity<>(getReservationService.getReservationsForUser(email), HttpStatus.OK);
    }

    @Operation(
            summary = "Cancel a reservation",
            description = "Allows a customer to cancel a specific reservation by providing the reservation ID.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @DeleteMapping("/reservations/{reservationId}")
    public ResponseEntity<Map<String, String>> cancelReservation(@PathVariable String reservationId, HttpServletRequest request) {
        String token = jwtService.verifyToken(request);
        String email = jwtService.getUsernameFromToken(token);
        return new ResponseEntity<>(reservationDeletionService.cancelReservation(reservationId, email), HttpStatus.OK);
    }

    @Operation(
            summary = "Get the user's current cart",
            description = "Fetches the current cart for the authenticated customer.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/cart")
    public ResponseEntity<CartDto> getCart(HttpServletRequest request) {
        String token = jwtService.verifyToken(request);
        String email = jwtService.getUsernameFromToken(token);
        CartDto cart = cartService.getCart(email);
        return new ResponseEntity<>(cart, HttpStatus.OK);
    }

    @Operation(
            summary = "Submit the order from the cart",
            description = "Allows a customer to submit their order from the cart for a specific reservation.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PutMapping("/cart/{reservationId}")
    public ResponseEntity<OrderDto> submitOrder(@PathVariable String reservationId, HttpServletRequest request) {
        String token = jwtService.verifyToken(request);
        String email = jwtService.getUsernameFromToken(token);
        OrderDto response = cartService.submitOrder(reservationId, email);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}