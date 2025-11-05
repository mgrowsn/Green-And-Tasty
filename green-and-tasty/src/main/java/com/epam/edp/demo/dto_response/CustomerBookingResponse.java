package com.epam.edp.demo.dto_response;

import lombok.Data;

@Data
public class CustomerBookingResponse {
    private String id;
    private String status;
    private String locationAddress;
    private String date;
    private String timeSlot;
    private String preOrder = "N/A";
    private String guestsNumber;

}
