package com.epam.edp.demo.dto_request;

import lombok.Data;

@Data
public class SignInRequest {
    private String email;
    private String password;
}
