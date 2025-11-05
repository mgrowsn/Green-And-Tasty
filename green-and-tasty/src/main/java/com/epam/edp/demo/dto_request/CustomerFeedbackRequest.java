package com.epam.edp.demo.dto_request;

import lombok.Data;

@Data
public class CustomerFeedbackRequest {
    private String reservationId;
    private String cuisineComment="";
    private String cuisineRating="";
    private String serviceComment="";
    private String serviceRating="";
}
