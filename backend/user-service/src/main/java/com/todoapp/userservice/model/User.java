package com.todoapp.userservice.model;

import lombok.Builder;
import lombok.Value;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * Immutable User entity
 * Following WebFlux guidelines with immutable POJOs
 */
@Value
@Builder(toBuilder = true)
@Table("users")
public class User {
    
    @Id
    String id;
    
    String email;
    
    String password;
    
    String firstName;
    
    String lastName;
    
    UserRole role;
    
    Boolean active;
    
    @CreatedDate
    LocalDateTime createdAt;
    
    @LastModifiedDate
    LocalDateTime updatedAt;
    
    String profilePictureUrl;
}
