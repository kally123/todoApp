package com.todoapp.userservice.controller;

import com.todoapp.userservice.dto.*;
import com.todoapp.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    
    private final UserService userService;
    
    @PostMapping("/auth/register")
    public Mono<ResponseEntity<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request)
            .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response))
            .timeout(Duration.ofSeconds(30))
            .onErrorResume(ex -> {
                log.error("Error during registration", ex);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            });
    }
    
    @PostMapping("/auth/login")
    public Mono<ResponseEntity<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request)
            .map(ResponseEntity::ok)
            .timeout(Duration.ofSeconds(30))
            .onErrorResume(ex -> {
                log.error("Error during login", ex);
                return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
            });
    }
    
    @GetMapping("/users/me")
    public Mono<ResponseEntity<UserDto>> getCurrentUser(Authentication authentication) {
        String userId = authentication.getName();
        return userService.getCurrentUser(userId)
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build())
            .timeout(Duration.ofSeconds(30));
    }
    
    @GetMapping("/users/{userId}")
    public Mono<ResponseEntity<UserDto>> getUserById(@PathVariable String userId) {
        return userService.getUserById(userId)
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build())
            .timeout(Duration.ofSeconds(30));
    }
    
    @PutMapping("/users/me")
    public Mono<ResponseEntity<UserDto>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication) {
        String userId = authentication.getName();
        return userService.updateProfile(userId, request)
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build())
            .timeout(Duration.ofSeconds(30));
    }
    
    @DeleteMapping("/users/me")
    public Mono<ResponseEntity<Void>> deactivateAccount(Authentication authentication) {
        String userId = authentication.getName();
        return userService.deactivateAccount(userId)
            .then(Mono.just(ResponseEntity.noContent().<Void>build()))
            .timeout(Duration.ofSeconds(30));
    }
}
