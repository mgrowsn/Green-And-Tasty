package com.epam.edp.demo.dto_request;

import lombok.Data;

@Data
public class CreateWaiterRequest {
    private String email;
    private String locationId;
}
