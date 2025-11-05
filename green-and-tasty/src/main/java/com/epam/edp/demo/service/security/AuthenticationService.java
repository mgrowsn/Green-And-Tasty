package com.epam.edp.demo.service.security;

import com.epam.edp.demo.dto_request.SignInRequest;
import com.epam.edp.demo.dto_request.SignUpRequest;
import com.epam.edp.demo.dto_response.SignInResponse;
import com.epam.edp.demo.dto_response.SignUpResponse;

public interface AuthenticationService {
    SignUpResponse SignUp(SignUpRequest signUpRequest);
    SignInResponse SignIn(SignInRequest signInRequest);
}
