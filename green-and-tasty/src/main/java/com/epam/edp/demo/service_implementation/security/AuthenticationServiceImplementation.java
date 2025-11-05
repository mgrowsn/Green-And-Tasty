package com.epam.edp.demo.service_implementation.security;

import com.epam.edp.demo.dto_request.SignInRequest;
import com.epam.edp.demo.dto_request.SignUpRequest;
import com.epam.edp.demo.dto_response.SignInResponse;
import com.epam.edp.demo.dto_response.SignUpResponse;
import com.epam.edp.demo.exception.BadRequestException;
import com.epam.edp.demo.exception.ConflictException;
import com.epam.edp.demo.exception.UnauthorizedException;
import com.epam.edp.demo.model.Role;
import com.epam.edp.demo.model.Users;
import com.epam.edp.demo.model.Waiters;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.repository.WaiterRepository;
import com.epam.edp.demo.service.security.AuthenticationService;
import com.epam.edp.demo.service.security.JWTService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImplementation implements AuthenticationService {


    private static final Pattern EMAIL_PATTERN = Pattern.compile("^(?!.*\\.\\.)[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserRepository userRepository;

    private final WaiterRepository waiterRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JWTService jwtService;

    public SignUpResponse SignUp(SignUpRequest signUpRequest) {

        isValidSignUp(signUpRequest);  // validates and if error throws Exception

        Optional<Users> userPresent = userRepository.findByEmail(signUpRequest.getEmail());

        if (userPresent.isPresent()) {
            throw new ConflictException("Email already exists");
        }

        Optional<Waiters> waiterPresent = waiterRepository.findByEmail(signUpRequest.getEmail());

        Users user = new Users(
                signUpRequest.getEmail(),
                0,
                signUpRequest.getFirstName(),
                signUpRequest.getLastName(),
                Role.CUSTOMER.name(),
                passwordEncoder.encode(signUpRequest.getPassword()));

        if (waiterPresent.isPresent()) {
            user.setRole(Role.WAITER.name());
        }

        userRepository.createUser(user);

        return new SignUpResponse("User created successfully");

    }

    public SignInResponse SignIn(SignInRequest signInRequest){
       isValidSignIn(signInRequest);  // validates and if error throws Exception

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            signInRequest.getEmail(),
                            signInRequest.getPassword()
                    )
            );
        } catch (UnauthorizedException e) {
            throw e;  // 👈 handle properly
        }
        Optional<Users> user = userRepository.findByEmail(signInRequest.getEmail());
        if (user.isEmpty()) {
            throw new UnauthorizedException("User not found");
        }

        //generate token
        String accessToken = jwtService.generateToken(user.get());

        SignInResponse response = new SignInResponse();
        response.setAccessToken(accessToken);
        response.setUsername(user.get().getFirstName() + " " + user.get().getLastName());
        response.setRole(user.get().getRole());
        return response;
    }


//    VALIDATION
    private void isValidSignIn(SignInRequest user) {
        validateSignInRequest(user);
        validateEmail(user.getEmail());
        validatePassword(user.getPassword());
    }

    private void validateSignInRequest(SignInRequest user) {
        boolean isEmailEmpty = (user.getEmail() == null || user.getEmail().trim().isEmpty());
        boolean isPasswordEmpty = (user.getPassword() == null || user.getPassword().trim().isEmpty());

        if (isEmailEmpty && isPasswordEmpty) {
            throw new BadRequestException("Invalid Request Body");
        }
        if (isEmailEmpty) {
            throw new BadRequestException("Email is required");
        }
        if (isPasswordEmpty) {
            throw new BadRequestException("Password is required");
        }
    }


    public void isValidSignUp(SignUpRequest user) {
        validateEmail(user.getEmail());
        validateName(user.getFirstName(), "First name");
        validateName(user.getLastName(), "Last name");
        validatePassword(user.getPassword());
    }

    private void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new BadRequestException("Email is required");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new BadRequestException("Invalid email format");
        }
    }

    private void validateName(String name, String fieldName) {
        if (name == null || name.trim().isEmpty()) {
            throw new BadRequestException(fieldName + " is required");
        }
        if (name.length() > 50) {
            throw new BadRequestException(fieldName + " is too long");
        }
        if (!name.matches("[a-zA-Z\\s\\-']+")) {
            throw new BadRequestException(fieldName + " contains invalid characters");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new BadRequestException("Password is required");
        }
        if (password.length() < 8 || password.length() > 16 ||
                !password.matches(".*[A-Z].*") ||
                !password.matches(".*[a-z].*") ||
                !password.matches(".*\\d.*") ||
                !password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            throw new BadRequestException("Password does not meet strength requirements");
        }
    }
}
