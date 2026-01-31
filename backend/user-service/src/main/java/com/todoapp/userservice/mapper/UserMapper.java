package com.todoapp.userservice.mapper;

import com.todoapp.userservice.dto.UserDto;
import com.todoapp.userservice.dto.UpdateProfileRequest;
import com.todoapp.userservice.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    
    public UserDto toDto(User entity) {
        return UserDto.builder()
            .id(entity.getId())
            .email(entity.getEmail())
            .firstName(entity.getFirstName())
            .lastName(entity.getLastName())
            .role(entity.getRole())
            .active(entity.getActive())
            .createdAt(entity.getCreatedAt())
            .profilePictureUrl(entity.getProfilePictureUrl())
            .build();
    }
    
    public User updateEntity(User existing, UpdateProfileRequest request) {
        return existing.toBuilder()
            .firstName(request.getFirstName() != null ? request.getFirstName() : existing.getFirstName())
            .lastName(request.getLastName() != null ? request.getLastName() : existing.getLastName())
            .profilePictureUrl(request.getProfilePictureUrl() != null ? request.getProfilePictureUrl() : existing.getProfilePictureUrl())
            .build();
    }
}
