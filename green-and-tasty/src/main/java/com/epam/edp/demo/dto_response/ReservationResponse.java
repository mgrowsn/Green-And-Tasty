package com.epam.edp.demo.dto_response;

import lombok.Data;

@Data
public class ReservationResponse {
    private String id;
    private String status;
    private String locationAddress;
    private String date;
    private String timeSlot;
    private String preOrder;
    private String guestsNumber;
}