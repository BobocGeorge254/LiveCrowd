package com.livecrowd.user_service.dto;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class UserResponse {
    private UUID id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private List<RoleResponse> roles;
    private boolean isVerified;
    private boolean isActive;
}

