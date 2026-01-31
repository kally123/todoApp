package com.todoapp.userservice.dto;

import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UpdateProfileRequest {
    
    @Size(min = 1, max = 50, message = "First name must be between 1 and 50 characters")
    String firstName;
    
    @Size(min = 1, max = 50, message = "Last name must be between 1 and 50 characters")
    String lastName;
    
    String profilePictureUrl;
}
