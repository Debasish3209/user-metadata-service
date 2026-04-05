package com.debasish.user_metadata_service.dto;

import lombok.Data;

@Data
public class UserRequest {
    private String userId;
    private String name;
    private String email;
    private String phone;
}