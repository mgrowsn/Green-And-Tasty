package com.epam.edp.demo.dto_response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpecialityDishes {
    private String name;
    private String weight;
    private String imageUrl;
    private String price;
}
