package com.epam.edp.demo.dto_response;

import lombok.Data;

import java.util.List;
@Data
public class FeedbackPageResponse {
    private int totalPages;
    private long totalElements;
    private int size;
    private int number;
    private boolean first;
    private boolean last;
    private int numberOfElements;
    private boolean empty;
    private List<String> sort; // e.g. ["date", "asc"]
    private List<FeedbackResponse> content;

}
