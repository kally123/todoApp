package com.todoapp.todoservice.service;

import lombok.Builder;
import lombok.Value;

/**
 * Immutable DTO for todo statistics
 */
@Value
@Builder
public class TodoStatsDto {
    Long totalTodos;
    Long completedTodos;
    Long pendingTodos;
    Long inProgressTodos;
}
