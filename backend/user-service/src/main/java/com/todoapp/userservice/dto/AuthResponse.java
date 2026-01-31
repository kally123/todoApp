package com.todoapp.userservice.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AuthResponse {
    String token;
    String tokenType;
    Long expiresIn;
    UserDto user;
}
