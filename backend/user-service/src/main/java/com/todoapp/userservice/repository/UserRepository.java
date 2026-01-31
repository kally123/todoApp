package com.todoapp.userservice.repository;

import com.todoapp.userservice.model.User;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

/**
 * Reactive Repository for User entities
 */
@Repository
public interface UserRepository extends ReactiveCrudRepository<User, String> {
    
    Mono<User> findByEmail(String email);
    
    Mono<Boolean> existsByEmail(String email);
    
    @Query("UPDATE users SET active = :active WHERE id = :userId")
    Mono<Integer> updateActiveStatus(@Param("userId") String userId, @Param("active") Boolean active);
}
