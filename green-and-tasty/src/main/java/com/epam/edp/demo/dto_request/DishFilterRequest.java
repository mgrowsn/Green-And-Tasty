package com.epam.edp.demo.dto_request;

import lombok.Data;

@Data
public class DishFilterRequest {
    private String dishType;
    private String sortBy;
}