package com.todoapp.todoservice.service;

import com.todoapp.todoservice.dto.CreateTodoRequest;
import com.todoapp.todoservice.dto.TodoDto;
import com.todoapp.todoservice.dto.UpdateTodoRequest;
import com.todoapp.todoservice.event.TodoEvent;
import com.todoapp.todoservice.exception.TodoNotFoundException;
import com.todoapp.todoservice.mapper.TodoMapper;
import com.todoapp.todoservice.model.Todo;
import com.todoapp.todoservice.model.TodoStatus;
import com.todoapp.todoservice.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Reactive Todo Service
 * Following WebFlux guidelines: All operations return Mono/Flux, never block()
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TodoService {
    
    private final TodoRepository todoRepository;
    private final TodoMapper todoMapper;
    private final EventPublisherService eventPublisherService;
    
    /**
     * Create a new todo
     * Returns Mono for reactive chain - NEVER use block()
     */
    public Mono<TodoDto> createTodo(String userId, CreateTodoRequest request) {
        return Mono.just(request)
            .doOnNext(req -> log.info("Creating todo for user: {}, title: {}", userId, req.getTitle()))
            .map(req -> todoMapper.toEntity(req, userId))
            .flatMap(todoRepository::save)
            .map(todoMapper::toDto)
            .doOnSuccess(todo -> {
                // Fire-and-forget event publishing - acceptable use of subscribe()
                eventPublisherService.publishTodoCreated(todo).subscribe(
                    result -> log.info("Published TodoCreated event for: {}", todo.getId()),
                    error -> log.error("Failed to publish TodoCreated event", error)
                );
            })
            .doOnSuccess(todo -> log.info("Successfully created todo: {}", todo.getId()))
            .doOnError(ex -> log.error("Failed to create todo for user: {}", userId, ex));
    }
    
    /**
     * Find all todos for a user
     * Using caching strategy for frequently accessed data
     */
    @Cacheable(value = "userTodos", key = "#userId")
    public Flux<TodoDto> findTodosByUser(String userId) {
        log.info("Fetching todos for user: {}", userId);
        return todoRepository.findByUserId(userId)
            .map(todoMapper::toDto)
            .doOnComplete(() -> log.info("Completed fetching todos for user: {}", userId));
    }
    
    /**
     * Find todo by ID
     * Direct query with error handling
     */
    public Mono<TodoDto> findTodoById(String userId, String todoId) {
        return todoRepository.findById(todoId)
            .filter(todo -> todo.getUserId().equals(userId))
            .map(todoMapper::toDto)
            .switchIfEmpty(Mono.error(new TodoNotFoundException("Todo not found with id: " + todoId)))
            .doOnSuccess(todo -> log.info("Found todo: {} for user: {}", todoId, userId))
            .doOnError(ex -> log.error("Error finding todo: {} for user: {}", todoId, userId, ex));
    }
    
    /**
     * Update todo
     * Following performance guidelines: Only update changed fields
     */
    @CacheEvict(value = "userTodos", key = "#userId")
    public Mono<TodoDto> updateTodo(String userId, String todoId, UpdateTodoRequest request) {
        return todoRepository.findById(todoId)
            .filter(todo -> todo.getUserId().equals(userId))
            .switchIfEmpty(Mono.error(new TodoNotFoundException("Todo not found with id: " + todoId)))
            .map(existing -> todoMapper.updateEntity(existing, request))
            .flatMap(todoRepository::save)
            .map(todoMapper::toDto)
            .doOnSuccess(todo -> {
                // Fire-and-forget event publishing
                eventPublisherService.publishTodoUpdated(todo).subscribe(
                    result -> log.info("Published TodoUpdated event for: {}", todo.getId()),
                    error -> log.error("Failed to publish TodoUpdated event", error)
                );
            })
            .doOnSuccess(todo -> log.info("Successfully updated todo: {}", todoId))
            .doOnError(ex -> log.error("Failed to update todo: {}", todoId, ex));
    }
    
    /**
     * Delete todo
     */
    @CacheEvict(value = "userTodos", key = "#userId")
    public Mono<Void> deleteTodo(String userId, String todoId) {
        return todoRepository.findById(todoId)
            .filter(todo -> todo.getUserId().equals(userId))
            .switchIfEmpty(Mono.error(new TodoNotFoundException("Todo not found with id: " + todoId)))
            .flatMap(todo -> todoRepository.deleteById(todoId)
                .then(Mono.just(todoMapper.toDto(todo))))
            .doOnSuccess(todo -> {
                // Fire-and-forget event publishing
                eventPublisherService.publishTodoDeleted(todo).subscribe(
                    result -> log.info("Published TodoDeleted event for: {}", todo.getId()),
                    error -> log.error("Failed to publish TodoDeleted event", error)
                );
            })
            .then()
            .doOnSuccess(v -> log.info("Successfully deleted todo: {}", todoId))
            .doOnError(ex -> log.error("Failed to delete todo: {}", todoId, ex));
    }
    
    /**
     * Mark todo as completed
     * Using direct update query for performance
     */
    @CacheEvict(value = "userTodos", key = "#userId")
    public Mono<TodoDto> markAsCompleted(String userId, String todoId) {
        return todoRepository.markAsCompleted(todoId, userId, LocalDateTime.now())
            .flatMap(updated -> {
                if (updated == 0) {
                    return Mono.error(new TodoNotFoundException("Todo not found with id: " + todoId));
                }
                return todoRepository.findById(todoId);
            })
            .map(todoMapper::toDto)
            .doOnSuccess(todo -> {
                eventPublisherService.publishTodoCompleted(todo).subscribe(
                    result -> log.info("Published TodoCompleted event for: {}", todo.getId()),
                    error -> log.error("Failed to publish TodoCompleted event", error)
                );
            })
            .doOnSuccess(todo -> log.info("Marked todo as completed: {}", todoId));
    }
    
    /**
     * Find todos by status
     */
    public Flux<TodoDto> findTodosByStatus(String userId, TodoStatus status) {
        return todoRepository.findByUserIdAndStatus(userId, status)
            .map(todoMapper::toDto)
            .doOnComplete(() -> log.info("Fetched todos with status: {} for user: {}", status, userId));
    }
    
    /**
     * Find overdue todos
     */
    public Flux<TodoDto> findOverdueTodos(String userId) {
        return todoRepository.findOverdueTodos(userId, LocalDateTime.now())
            .map(todoMapper::toDto)
            .doOnComplete(() -> log.info("Fetched overdue todos for user: {}", userId));
    }
    
    /**
     * Get todo statistics
     * Parallel processing for better performance
     */
    public Mono<TodoStatsDto> getTodoStatistics(String userId) {
        Mono<Long> totalMono = todoRepository.countByUserId(userId).cache();
        Mono<Long> completedMono = todoRepository.countByUserIdAndStatus(userId, TodoStatus.COMPLETED).cache();
        Mono<Long> pendingMono = todoRepository.countByUserIdAndStatus(userId, TodoStatus.PENDING).cache();
        Mono<Long> inProgressMono = todoRepository.countByUserIdAndStatus(userId, TodoStatus.IN_PROGRESS).cache();
        
        return Mono.zip(totalMono, completedMono, pendingMono, inProgressMono)
            .map(tuple -> TodoStatsDto.builder()
                .totalTodos(tuple.getT1())
                .completedTodos(tuple.getT2())
                .pendingTodos(tuple.getT3())
                .inProgressTodos(tuple.getT4())
                .build())
            .doOnSuccess(stats -> log.info("Fetched statistics for user: {}", userId));
    }
}




