package com.epam.edp.demo.dto_request;

import lombok.Data;

@Data
public class CustomerBookingRequest {
    private String locationId;
    private String tableNumber;
    private String date;
    private String guestsNumber;
    private String timeFrom;
    private String timeTo;
}
