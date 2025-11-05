package com.epam.edp.demo.dto_response;

import lombok.Data;

@Data
public class SignInResponse {
    private String accessToken;
    private String username;
    private String role;
}
