package com.epam.edp.demo.service;

import com.epam.edp.demo.dto_response.FeedbackPageResponse;

import java.util.List;

public interface GetLocationFeedbacksService {
    FeedbackPageResponse getFeedbackByLocationAndType(String locationId, String type, int page, int size, List<String> sort);
}
