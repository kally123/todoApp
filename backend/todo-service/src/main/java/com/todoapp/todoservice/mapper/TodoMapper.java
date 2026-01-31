package com.todoapp.todoservice.mapper;

import com.todoapp.todoservice.dto.CreateTodoRequest;
import com.todoapp.todoservice.dto.TodoDto;
import com.todoapp.todoservice.dto.UpdateTodoRequest;
import com.todoapp.todoservice.model.Todo;
import com.todoapp.todoservice.model.TodoStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Mapper for Todo entities and DTOs
 * Using immutable toBuilder() pattern for updates
 */
@Component
public class TodoMapper {
    
    public Todo toEntity(CreateTodoRequest request, String userId) {
        return Todo.builder()
            .id(UUID.randomUUID().toString())
            .userId(userId)
            .title(request.getTitle())
            .description(request.getDescription())
            .status(TodoStatus.PENDING)
            .priority(request.getPriority())
            .dueDate(request.getDueDate())
            .category(request.getCategory())
            .completed(false)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }
    
    public TodoDto toDto(Todo entity) {
        return TodoDto.builder()
            .id(entity.getId())
            .userId(entity.getUserId())
            .title(entity.getTitle())
            .description(entity.getDescription())
            .status(entity.getStatus())
            .priority(entity.getPriority())
            .dueDate(entity.getDueDate())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .category(entity.getCategory())
            .completed(entity.getCompleted())
            .build();
    }
    
    /**
     * Update entity using toBuilder() pattern - creates new immutable instance
     */
    public Todo updateEntity(Todo existing, UpdateTodoRequest request) {
        return existing.toBuilder()
            .title(request.getTitle() != null ? request.getTitle() : existing.getTitle())
            .description(request.getDescription() != null ? request.getDescription() : existing.getDescription())
            .status(request.getStatus() != null ? request.getStatus() : existing.getStatus())
            .priority(request.getPriority() != null ? request.getPriority() : existing.getPriority())
            .dueDate(request.getDueDate() != null ? request.getDueDate() : existing.getDueDate())
            .category(request.getCategory() != null ? request.getCategory() : existing.getCategory())
            .completed(request.getCompleted() != null ? request.getCompleted() : existing.getCompleted())
            .updatedAt(LocalDateTime.now())
            .build();
    }
}
