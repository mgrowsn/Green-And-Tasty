package com.epam.edp.demo.service;

import com.epam.edp.demo.dto_response.ReservationResponse;

import java.util.List;

public interface GetReservationService
{
    List<ReservationResponse> getReservationsForUser(String email);
}
