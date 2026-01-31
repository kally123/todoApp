package com.todoapp.todoservice.model;

import lombok.Builder;
import lombok.Value;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * Immutable Todo entity using @Value and @Builder pattern
 * Following WebFlux guidelines: All POJOs should be immutable
 */
@Value
@Builder(toBuilder = true)
@Table("todos")
public class Todo {
    
    @Id
    String id;
    
    String userId;
    
    String title;
    
    String description;
    
    TodoStatus status;
    
    TodoPriority priority;
    
    LocalDateTime dueDate;
    
    @CreatedDate
    LocalDateTime createdAt;
    
    @LastModifiedDate
    LocalDateTime updatedAt;
    
    String category;
    
    Boolean completed;
}
