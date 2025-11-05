package com.epam.edp.demo.dto_response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CustomerFeedbackResponse {
    private String feedbackId;
    private String reservationId;
    private String rating;
    private String comment;
    private String customerEmail;
    private String waiterEmail;
    private String type;

}
