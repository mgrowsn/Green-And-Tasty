package com.epam.edp.demo.dto_request;

import lombok.Data;
import org.springframework.stereotype.Component;

@Data
@Component
public class ReservationGet {
    private String reservationId;
    private String customerEmail;
    private String slotId;
    private String waiterEmail;
    private String date;
    private String status;
    private int numberOfGuests;
    private String time;
    private String locationAddress;
    private String tableNumber;
    private String preOrder;
    private String feedbackId;
    private String userInfo;


}