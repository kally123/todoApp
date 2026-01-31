package com.todoapp.todoservice.dto;

import com.todoapp.todoservice.model.TodoPriority;
import com.todoapp.todoservice.model.TodoStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

/**
 * Immutable DTO for creating a new todo
 * Using @Value for immutability as per WebFlux guidelines
 */
@Value
@Builder
public class CreateTodoRequest {
    
    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    String title;
    
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    String description;
    
    @NotNull(message = "Priority is required")
    TodoPriority priority;
    
    LocalDateTime dueDate;
    
    @Size(max = 50, message = "Category must not exceed 50 characters")
    String category;
}
