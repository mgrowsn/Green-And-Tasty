package com.epam.edp.demo.service;

import com.epam.edp.demo.dto_request.CustomerBookingRequest;
import com.epam.edp.demo.dto_request.CustomerBookingUpdateRequest;
import com.epam.edp.demo.dto_response.CustomerBookingResponse;

public interface CustomerReservationService {
    CustomerBookingResponse createBooking(CustomerBookingRequest request, String customerEmail);
    CustomerBookingResponse updateBooking(String reservationId, CustomerBookingUpdateRequest request, String customerEmail);
}
