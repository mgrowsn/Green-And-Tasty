package com.epam.edp.demo.dto_response;

import java.util.List;

public class DishListResponse {
    private List<DishDto> content;

    public DishListResponse() {
    }

    public DishListResponse(List<DishDto> content) {
        this.content = content;
    }

    public List<DishDto> getContent() {
        return content;
    }

    public void setContent(List<DishDto> content) {
        this.content = content;
    }
}