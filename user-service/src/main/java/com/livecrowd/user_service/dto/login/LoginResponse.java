package com.livecrowd.user_service.dto.login;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    private String token;
    private String refresh;
    private String type = "Bearer";
    private String username;

    public LoginResponse(String token, String refresh, String username) {
        this.token = token;
        this.refresh = refresh;
        this.username = username;
    }
}
