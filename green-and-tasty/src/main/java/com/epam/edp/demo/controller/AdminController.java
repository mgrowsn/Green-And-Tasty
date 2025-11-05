package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto_request.CreateWaiterRequest;
import com.epam.edp.demo.dto_response.CreateWaiterResponse;
import com.epam.edp.demo.service.AdminWaiterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Admin", description = "Admin APIs for managing waiters and customers")
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminWaiterService adminWaiterService;

    @Operation(
            summary = "Create a new waiter",
            description = "This API allows the admin to create a new waiter by providing the necessary details.",
            security = @SecurityRequirement(name = "bearerAuth") // Requires authentication
    )
    @PostMapping("/create-waiter")
    public ResponseEntity<CreateWaiterResponse> createWaiter(@RequestBody CreateWaiterRequest createWaiterRequest) {
        return new ResponseEntity<>(adminWaiterService.createWaiter(createWaiterRequest), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Update a waiter to a customer",
            description = "This API allows the admin to update a waiter to a customer by providing the waiter's email.",
            security = @SecurityRequirement(name = "bearerAuth") // Requires authentication
    )
    @PutMapping("/update-waiter/{email}")
    public ResponseEntity<CreateWaiterResponse> updateWaiter(@PathVariable String email) {
        return new ResponseEntity<>(adminWaiterService.updateWaiterToCustomer(email), HttpStatus.CREATED);
    }
}
