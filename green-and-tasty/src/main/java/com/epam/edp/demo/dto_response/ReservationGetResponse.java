package com.epam.edp.demo.dto_response;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Component;

@Data
@Component
@AllArgsConstructor
public class ReservationGetResponse {
    private String id;
    private String status;
    private String locationAddress;
    private String date;
    private String timeSlot;
    private String preOrder;
    private String guestsNumber;
    private String feedbackId;
    private String userInfo;
    private String tableNumber;

    // Default constructor
    public ReservationGetResponse() {
        this.preOrder = "NA";
        this.feedbackId = "1";
    }
}