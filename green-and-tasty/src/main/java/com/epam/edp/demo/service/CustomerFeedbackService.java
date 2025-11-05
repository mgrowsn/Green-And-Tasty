package com.epam.edp.demo.service;

import com.epam.edp.demo.dto_request.CustomerFeedbackRequest;
import com.epam.edp.demo.dto_response.CustomerFeedbackResponse;

import java.util.List;

public interface CustomerFeedbackService {
    String createFeedback(CustomerFeedbackRequest request, String customerEmail);
    String updateFeedback(CustomerFeedbackRequest request, String customerEmail);
    List<CustomerFeedbackResponse> getFeedbacks(String reservationId, String customerEmail);
}
