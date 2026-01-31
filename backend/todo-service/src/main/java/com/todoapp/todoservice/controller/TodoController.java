package com.todoapp.todoservice.controller;

import com.todoapp.todoservice.dto.CreateTodoRequest;
import com.todoapp.todoservice.dto.TodoDto;
import com.todoapp.todoservice.dto.UpdateTodoRequest;
import com.todoapp.todoservice.model.TodoStatus;
import com.todoapp.todoservice.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Reactive REST controller for Todo operations
 * Following WebFlux guidelines: All endpoints return Mono/Flux
 */
@RestController
@RequestMapping("/api/v1/todos")
@RequiredArgsConstructor
@Slf4j
public class TodoController {
    
    private final TodoService todoService;
    
    /**
     * Create a new todo
     * Returns Mono<ResponseEntity> for reactive response with proper status code
     */
    @PostMapping
    public Mono<ResponseEntity<TodoDto>> createTodo(
            @Valid @RequestBody CreateTodoRequest request,
            Authentication authentication) {
        
        String userId = authentication.getName();
        return todoService.createTodo(userId, request)
            .map(todo -> ResponseEntity.status(HttpStatus.CREATED).body(todo))
            .timeout(Duration.ofSeconds(30))
            .doOnSuccess(response -> log.info("Created todo for user: {}", userId))
            .onErrorResume(ex -> {
                log.error("Error creating todo", ex);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            });
    }
    
    /**
     * Get all todos for authenticated user
     */
    @GetMapping
    public Flux<TodoDto> getAllTodos(Authentication authentication) {
        String userId = authentication.getName();
        return todoService.findTodosByUser(userId)
            .timeout(Duration.ofSeconds(30))
            .doOnComplete(() -> log.info("Retrieved all todos for user: {}", userId))
            .onErrorResume(ex -> {
                log.error("Error fetching todos", ex);
                return Flux.empty();
            });
    }
    
    /**
     * Get todo by ID
     */
    @GetMapping("/{todoId}")
    public Mono<ResponseEntity<TodoDto>> getTodoById(
            @PathVariable String todoId,
            Authentication authentication) {
        
        String userId = authentication.getName();
        return todoService.findTodoById(userId, todoId)
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build())
            .timeout(Duration.ofSeconds(30))
            .onErrorResume(ex -> {
                log.error("Error fetching todo: {}", todoId, ex);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            });
    }
    
    /**
     * Update todo
     */
    @PutMapping("/{todoId}")
    public Mono<ResponseEntity<TodoDto>> updateTodo(
            @PathVariable String todoId,
            @Valid @RequestBody UpdateTodoRequest request,
            Authentication authentication) {
        
        String userId = authentication.getName();
        return todoService.updateTodo(userId, todoId, request)
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build())
            .timeout(Duration.ofSeconds(30))
            .onErrorResume(ex -> {
                log.error("Error updating todo: {}", todoId, ex);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            });
    }
    
    /**
     * Delete todo
     */
    @DeleteMapping("/{todoId}")
    public Mono<ResponseEntity<Void>> deleteTodo(
            @PathVariable String todoId,
            Authentication authentication) {
        
        String userId = authentication.getName();
        return todoService.deleteTodo(userId, todoId)
            .then(Mono.just(ResponseEntity.noContent().<Void>build()))
            .defaultIfEmpty(ResponseEntity.notFound().build())
            .timeout(Duration.ofSeconds(30))
            .onErrorResume(ex -> {
                log.error("Error deleting todo: {}", todoId, ex);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            });
    }
    
    /**
     * Mark todo as completed
     */
    @PatchMapping("/{todoId}/complete")
    public Mono<ResponseEntity<TodoDto>> markAsCompleted(
            @PathVariable String todoId,
            Authentication authentication) {
        
        String userId = authentication.getName();
        return todoService.markAsCompleted(userId, todoId)
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build())
            .timeout(Duration.ofSeconds(30));
    }
    
    /**
     * Get todos by status
     */
    @GetMapping("/status/{status}")
    public Flux<TodoDto> getTodosByStatus(
            @PathVariable TodoStatus status,
            Authentication authentication) {
        
        String userId = authentication.getName();
        return todoService.findTodosByStatus(userId, status)
            .timeout(Duration.ofSeconds(30))
            .onErrorResume(ex -> {
                log.error("Error fetching todos by status", ex);
                return Flux.empty();
            });
    }
    
    /**
     * Get overdue todos
     */
    @GetMapping("/overdue")
    public Flux<TodoDto> getOverdueTodos(Authentication authentication) {
        String userId = authentication.getName();
        return todoService.findOverdueTodos(userId)
            .timeout(Duration.ofSeconds(30))
            .onErrorResume(ex -> {
                log.error("Error fetching overdue todos", ex);
                return Flux.empty();
            });
    }
    
    /**
     * Get todo statistics
     */
    @GetMapping("/stats")
    public Mono<ResponseEntity<Object>> getTodoStatistics(Authentication authentication) {
        String userId = authentication.getName();
        return todoService.getTodoStatistics(userId)
            .map(stats -> ResponseEntity.ok((Object) stats))
            .defaultIfEmpty(ResponseEntity.notFound().build())
            .timeout(Duration.ofSeconds(30));
    }
}
