package com.epam.edp.demo.service;

import com.epam.edp.demo.dto_request.CreateWaiterRequest;
import com.epam.edp.demo.dto_response.CreateWaiterResponse;

public interface AdminWaiterService {
    CreateWaiterResponse createWaiter(CreateWaiterRequest createWaiterRequest);

    CreateWaiterResponse updateWaiterToCustomer(String email);
}