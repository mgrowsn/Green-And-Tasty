package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto_request.SignInRequest;
import com.epam.edp.demo.dto_request.SignUpRequest;
import com.epam.edp.demo.dto_response.SignInResponse;
import com.epam.edp.demo.dto_response.SignUpResponse;
import com.epam.edp.demo.service.security.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication", description = "APIs for user authentication, including sign-up and sign-in")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @Operation(
            summary = "Sign up a new user",
            description = "This API allows a new user to register by providing their details. The user will receive a confirmation response upon successful registration."
    )
    @PostMapping("/sign-up")
    public ResponseEntity<SignUpResponse> signUp(@RequestBody SignUpRequest user) {
        return new ResponseEntity<>(authenticationService.SignUp(user), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Sign in an existing user",
            description = "This API allows an existing user to log in by providing their credentials. The user will receive a token upon successful authentication."
    )
    @PostMapping("/sign-in")
    public ResponseEntity<SignInResponse> signIn(@RequestBody SignInRequest signInRequest) {
        return new ResponseEntity<>(authenticationService.SignIn(signInRequest), HttpStatus.OK);
    }
}