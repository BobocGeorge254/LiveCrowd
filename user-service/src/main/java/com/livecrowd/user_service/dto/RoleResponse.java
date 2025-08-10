package com.livecrowd.user_service.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class RoleResponse {
    private UUID id;
    private String name;
}