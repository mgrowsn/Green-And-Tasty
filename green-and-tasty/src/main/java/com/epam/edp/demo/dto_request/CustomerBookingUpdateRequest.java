package com.epam.edp.demo.dto_request;

import lombok.Data;

@Data
public class CustomerBookingUpdateRequest {
    private String date;
    private String timeFrom;
    private String timeTo;
    private String guestsNumber;
}
