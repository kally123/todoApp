package com.todoapp.todoservice.dto;

import com.todoapp.todoservice.model.TodoPriority;
import com.todoapp.todoservice.model.TodoStatus;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

/**
 * Immutable DTO for todo responses
 * Following WebFlux guidelines with immutable POJOs
 */
@Value
@Builder
public class TodoDto {
    
    String id;
    String userId;
    String title;
    String description;
    TodoStatus status;
    TodoPriority priority;
    LocalDateTime dueDate;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    String category;
    Boolean completed;
}
