package com.epam.edp.demo.service.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.userdetails.UserDetails;

public interface JWTService {
    String getUsernameFromToken(String Token);

    String generateToken(UserDetails userdetails);

    boolean validateToken(String token, UserDetails userdetails);

    String verifyToken(HttpServletRequest request);
}
