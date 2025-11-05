package com.epam.edp.demo.controller;

import com.epam.edp.demo.exception.UnauthorizedException;
import com.epam.edp.demo.model.Users;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.service.security.JWTService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@Tag(name = "Profile", description = "APIs for managing user profiles")
@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final JWTService jwtService;
    private final UserRepository userRepository;

    @Operation(
            summary = "Get user profile",
            description = "Fetches the profile details of the currently authenticated user.",
            security = @SecurityRequirement(name = "bearerAuth") // Requires authentication
    )
    @GetMapping
    public Users getProfile(HttpServletRequest request) {
        String token = jwtService.verifyToken(request);
        String username = jwtService.getUsernameFromToken(token);
        Optional<Users> user = userRepository.findByEmail(username);
        if (user.isPresent()) {
            return user.get();
        }
        throw new UnauthorizedException("Unauthorized");
    }
}