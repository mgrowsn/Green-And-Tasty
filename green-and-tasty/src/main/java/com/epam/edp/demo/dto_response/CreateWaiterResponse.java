package com.epam.edp.demo.dto_response;

import lombok.Data;

@Data
public class CreateWaiterResponse {
    private String message;

    public CreateWaiterResponse(String message) {
        this.message = message;
    }
}
