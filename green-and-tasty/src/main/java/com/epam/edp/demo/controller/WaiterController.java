package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto_request.BookingWaiterRequest;
import com.epam.edp.demo.dto_response.BookingWaiterResponse;
import com.epam.edp.demo.dto_response.ReservationGetResponse;
import com.epam.edp.demo.service.ReservationDeletionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.epam.edp.demo.dto_request.UpdateRequestWaiter;
import com.epam.edp.demo.service.ReservationGetService;
import com.epam.edp.demo.service.ReservationWaiterService;
import com.epam.edp.demo.service.security.JWTService;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "Reservation Waiter APIs", description = "APIs for waiters to manage reservations")
@RestController
@RequestMapping("/api/v1/waiter")
@RequiredArgsConstructor
public class WaiterController {
    private final JWTService jwtService;
    private final ReservationWaiterService reservationWaiterService;
    private final ReservationGetService reservationService;
    private final ReservationDeletionService reservationDeletionService;

    @Operation(
            summary = "Get waiter information",
            description = "Returns basic information about waiters.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/waiter")
    public String waiter() {
        return "waiter";
    }

    @Operation(
            summary = "Get user reservations",
            description = "Fetches reservations made by the user.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/reservations")
    public ResponseEntity<List<ReservationGetResponse>> getUserReservations(HttpServletRequest request) {
        String token = jwtService.verifyToken(request);
        String email = jwtService.getUsernameFromToken(token);
        return new ResponseEntity<>(reservationService.getReservationsForUser(email), HttpStatus.OK);
    }

    @Operation(
            summary = "Create reservation by waiter",
            description = "Allows a waiter to create a reservation.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping("/reservations")
    public ResponseEntity<BookingWaiterResponse> createReservationByWaiter(@RequestBody BookingWaiterRequest request, HttpServletRequest requestB) {
        String token = jwtService.verifyToken(requestB);
        String waiterEmail = jwtService.getUsernameFromToken(token);
        return new ResponseEntity<>(reservationWaiterService.createReservationByWaiter(request, waiterEmail), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Update reservation by waiter",
            description = "Allows a waiter to update an existing reservation.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PutMapping("/reservations")
    public ResponseEntity<String> updateReservationByWaiter(@RequestBody UpdateRequestWaiter request) {
        return new ResponseEntity<>(reservationWaiterService.updateReservationByWaiter(request), HttpStatus.OK);
    }

    @Operation(
            summary = "Delete a reservation by waiter",
            description = "Allows a waiter to delete an existing reservation by ID.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @DeleteMapping("/reservations/{reservationId}")
    public ResponseEntity<Map<String,String>> deleteReservation(@PathVariable String reservationId, HttpServletRequest request) {
        String token = jwtService.verifyToken(request);
        String waiterEmail = jwtService.getUsernameFromToken(token);
        reservationDeletionService.cancelReservation(reservationId, waiterEmail);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Reservation deleted successfully");
        return ResponseEntity.ok(response);
    }
}
