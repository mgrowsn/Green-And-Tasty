package com.epam.edp.demo.service_implementation;

import com.epam.edp.demo.dto_request.CreateWaiterRequest;
import com.epam.edp.demo.dto_response.CreateWaiterResponse;
import com.epam.edp.demo.exception.ConflictException;
import com.epam.edp.demo.model.Users;
import com.epam.edp.demo.model.Waiters;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.repository.WaiterRepository;
import com.epam.edp.demo.service.AdminWaiterService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AdminWaiterServiceImplementation implements AdminWaiterService {

    private final WaiterRepository waiterRepository;

    private final UserRepository userRepository;

    //Create Waiter
    public CreateWaiterResponse createWaiter(CreateWaiterRequest createWaiterRequest) {
        Optional<Waiters> getWaiterByEmail = waiterRepository.findByEmail(createWaiterRequest.getEmail());
        if (getWaiterByEmail.isPresent()) {
            throw new ConflictException("Email already exists");
        }

        Optional<Users> getUserByEmail = userRepository.findByEmail(createWaiterRequest.getEmail());
        if (getUserByEmail.isPresent()) {
            throw new ConflictException("User already exists as Customer");
        }

        Waiters waiter = new Waiters(createWaiterRequest.getEmail(), createWaiterRequest.getLocationId(), "6");
        waiterRepository.createUser(waiter);
        return new CreateWaiterResponse("Waiter Created Successfully");
    }

    //Update Waiter to Customer
    public CreateWaiterResponse updateWaiterToCustomer(String email) {
        Optional<Waiters> getWaiterByEmail = waiterRepository.findByEmail(email);
        if (getWaiterByEmail.isEmpty()) {
            throw new ConflictException("Waiter does not exist");
        }
        Waiters waiter = new Waiters(email, getWaiterByEmail.get().getLocationId(), getWaiterByEmail.get().getServiceRating());
        waiterRepository.updateUserToCustomer(waiter);
        return new CreateWaiterResponse("Waiter Converted Successfully as Customer");
    }
}
