package com.todoapp.userservice.dto;

import com.todoapp.userservice.model.UserRole;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Value
@Builder
public class UserDto {
    String id;
    String email;
    String firstName;
    String lastName;
    UserRole role;
    Boolean active;
    LocalDateTime createdAt;
    String profilePictureUrl;
}
