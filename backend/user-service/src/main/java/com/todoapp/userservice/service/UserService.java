package com.todoapp.userservice.service;

import com.todoapp.userservice.dto.*;
import com.todoapp.userservice.exception.UserAlreadyExistsException;
import com.todoapp.userservice.exception.UserNotFoundException;
import com.todoapp.userservice.exception.InvalidCredentialsException;
import com.todoapp.userservice.mapper.UserMapper;
import com.todoapp.userservice.model.User;
import com.todoapp.userservice.model.UserRole;
import com.todoapp.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;

/**
 * Reactive User Service
 * All operations return Mono/Flux for reactive chains
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final EventPublisherService eventPublisherService;
    
    /**
     * Register a new user
     */
    public Mono<AuthResponse> register(RegisterRequest request) {
        return userRepository.existsByEmail(request.getEmail())
            .flatMap(exists -> {
                if (exists) {
                    return Mono.error(new UserAlreadyExistsException("User with email already exists"));
                }
                return encodePassword(request.getPassword())
                    .map(encodedPassword -> createUser(request, encodedPassword))
                    .flatMap(userRepository::save)
                    .flatMap(user -> generateAuthResponse(user))
                    .doOnSuccess(authResponse -> {
                        // Fire-and-forget event publishing
                        eventPublisherService.publishUserRegistered(authResponse.getUser()).subscribe(
                            result -> log.info("Published UserRegistered event for: {}", authResponse.getUser().getId()),
                            error -> log.error("Failed to publish UserRegistered event", error)
                        );
                    });
            })
            .doOnSuccess(response -> log.info("User registered successfully: {}", request.getEmail()))
            .doOnError(ex -> log.error("Failed to register user: {}", request.getEmail(), ex));
    }
    
    /**
     * Login user
     */
    public Mono<AuthResponse> login(LoginRequest request) {
        return userRepository.findByEmail(request.getEmail())
            .switchIfEmpty(Mono.error(new InvalidCredentialsException("Invalid email or password")))
            .filterWhen(user -> validatePassword(request.getPassword(), user.getPassword()))
            .switchIfEmpty(Mono.error(new InvalidCredentialsException("Invalid email or password")))
            .filter(User::getActive)
            .switchIfEmpty(Mono.error(new InvalidCredentialsException("User account is inactive")))
            .flatMap(this::generateAuthResponse)
            .doOnSuccess(response -> log.info("User logged in successfully: {}", request.getEmail()))
            .doOnError(ex -> log.error("Failed to login user: {}", request.getEmail(), ex));
    }
    
    /**
     * Get user by ID
     */
    public Mono<UserDto> getUserById(String userId) {
        return userRepository.findById(userId)
            .map(userMapper::toDto)
            .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with id: " + userId)))
            .doOnSuccess(user -> log.info("Found user: {}", userId))
            .doOnError(ex -> log.error("Error finding user: {}", userId, ex));
    }
    
    /**
     * Get current user profile
     */
    public Mono<UserDto> getCurrentUser(String userId) {
        return getUserById(userId);
    }
    
    /**
     * Update user profile
     */
    public Mono<UserDto> updateProfile(String userId, UpdateProfileRequest request) {
        return userRepository.findById(userId)
            .switchIfEmpty(Mono.error(new UserNotFoundException("User not found")))
            .map(existing -> userMapper.updateEntity(existing, request))
            .flatMap(userRepository::save)
            .map(userMapper::toDto)
            .doOnSuccess(user -> log.info("Updated user profile: {}", userId))
            .doOnError(ex -> log.error("Failed to update user profile: {}", userId, ex));
    }
    
    /**
     * Deactivate user account
     */
    public Mono<Void> deactivateAccount(String userId) {
        return userRepository.updateActiveStatus(userId, false)
            .flatMap(updated -> {
                if (updated == 0) {
                    return Mono.error(new UserNotFoundException("User not found"));
                }
                return Mono.empty();
            })
            .then()
            .doOnSuccess(v -> log.info("Deactivated user account: {}", userId));
    }
    
    // Helper methods
    
    private User createUser(RegisterRequest request, String encodedPassword) {
        return User.builder()
            .id(UUID.randomUUID().toString())
            .email(request.getEmail())
            .password(encodedPassword)
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .role(UserRole.USER)
            .active(true)
            .build();
    }
    
    private Mono<String> encodePassword(String rawPassword) {
        return Mono.fromCallable(() -> passwordEncoder.encode(rawPassword))
            .subscribeOn(Schedulers.boundedElastic());
    }
    
    private Mono<Boolean> validatePassword(String rawPassword, String encodedPassword) {
        return Mono.fromCallable(() -> passwordEncoder.matches(rawPassword, encodedPassword))
            .subscribeOn(Schedulers.boundedElastic());
    }
    
    private Mono<AuthResponse> generateAuthResponse(User user) {
        return jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name())
            .map(token -> AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationMillis())
                .user(userMapper.toDto(user))
                .build());
    }
}
