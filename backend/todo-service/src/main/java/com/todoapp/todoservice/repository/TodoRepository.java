package com.todoapp.todoservice.repository;

import com.todoapp.todoservice.model.Todo;
import com.todoapp.todoservice.model.TodoStatus;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

/**
 * Reactive Repository for Todo entities
 * REQUIRED: Use ReactiveCrudRepository for WebFlux, NEVER JpaRepository
 */
@Repository
public interface TodoRepository extends ReactiveCrudRepository<Todo, String> {
    
    /**
     * Find all todos for a specific user
     */
    Flux<Todo> findByUserId(String userId);
    
    /**
     * Find todos by user and status
     */
    Flux<Todo> findByUserIdAndStatus(String userId, TodoStatus status);
    
    /**
     * Find todos by user and completed status
     */
    Flux<Todo> findByUserIdAndCompleted(String userId, Boolean completed);
    
    /**
     * Find overdue todos
     * Custom query to bind directly to entity - efficient query
     */
    @Query("SELECT * FROM todos WHERE user_id = :userId AND due_date < :now AND completed = false")
    Flux<Todo> findOverdueTodos(@Param("userId") String userId, @Param("now") LocalDateTime now);
    
    /**
     * Count todos by user and status
     */
    Mono<Long> countByUserIdAndStatus(String userId, TodoStatus status);
    
    /**
     * Find todos by category
     */
    Flux<Todo> findByUserIdAndCategory(String userId, String category);
    
    /**
     * Delete all todos for a user
     */
    Mono<Void> deleteByUserId(String userId);
    
    /**
     * Update todo status - Direct update query instead of loading entire entity
     * Following performance guidelines: Use update queries instead of save
     */
    @Query("UPDATE todos SET status = :status, updated_at = :updatedAt WHERE id = :todoId AND user_id = :userId")
    Mono<Integer> updateStatus(@Param("todoId") String todoId, 
                               @Param("userId") String userId,
                               @Param("status") String status, 
                               @Param("updatedAt") LocalDateTime updatedAt);
    
    /**
     * Mark todo as completed
     */
    @Query("UPDATE todos SET completed = true, status = 'COMPLETED', updated_at = :updatedAt WHERE id = :todoId AND user_id = :userId")
    Mono<Integer> markAsCompleted(@Param("todoId") String todoId, 
                                  @Param("userId") String userId,
                                  @Param("updatedAt") LocalDateTime updatedAt);
    /**
     * Count total todos for user
     */
    Mono<Long> countByUserId(String userId);
}

