package com.epam.edp.demo.service;
import java.util.Map;

public interface ReservationDeletionService
{
    Map<String,String> cancelReservation(String reservationId, String userEmail);
}