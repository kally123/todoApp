package com.todoapp.todoservice.event;

import com.todoapp.todoservice.model.TodoPriority;
import com.todoapp.todoservice.model.TodoStatus;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

/**
 * Immutable event for todo domain events
 * Following event-driven architecture guidelines
 */
@Value
@Builder
public class TodoEvent {
    
    String eventId;
    String eventType;
    LocalDateTime eventTime;
    String source;
    String subject;
    String dataVersion;
    TodoEventData data;
    TodoEventMetadata metadata;
    
    @Value
    @Builder
    public static class TodoEventData {
        String todoId;
        String userId;
        String title;
        String description;
        TodoStatus status;
        TodoPriority priority;
        LocalDateTime dueDate;
        String category;
        Boolean completed;
    }
    
    @Value
    @Builder
    public static class TodoEventMetadata {
        String correlationId;
        String causationId;
        String userId;
    }
}
