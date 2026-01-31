package com.todoapp.userservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todoapp.userservice.dto.UserDto;
import com.todoapp.userservice.event.UserEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventPublisherService {
    
    private final ReactiveKafkaProducerTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    @Value("${kafka.topic.user-events}")
    private String userEventsTopic;
    
    public Mono<Void> publishUserRegistered(UserDto user) {
        return publishEvent("user.registered.v1", user)
            .doOnSuccess(v -> log.info("Published UserRegistered event for: {}", user.getId()))
            .doOnError(ex -> log.error("Failed to publish UserRegistered event", ex));
    }
    
    public Mono<Void> publishUserUpdated(UserDto user) {
        return publishEvent("user.updated.v1", user)
            .doOnSuccess(v -> log.info("Published UserUpdated event for: {}", user.getId()))
            .doOnError(ex -> log.error("Failed to publish UserUpdated event", ex));
    }
    
    private Mono<Void> publishEvent(String eventType, UserDto user) {
        return Mono.fromCallable(() -> {
            UserEvent event = UserEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .eventTime(LocalDateTime.now())
                .source("user-service")
                .subject("user-" + user.getId())
                .dataVersion("1.0")
                .data(UserEvent.UserEventData.builder()
                    .userId(user.getId())
                    .email(user.getEmail())
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .role(user.getRole().name())
                    .build())
                .metadata(UserEvent.UserEventMetadata.builder()
                    .correlationId(UUID.randomUUID().toString())
                    .causationId(UUID.randomUUID().toString())
                    .userId(user.getId())
                    .build())
                .build();
            
            return objectMapper.writeValueAsString(event);
        })
        .flatMap(eventJson -> kafkaTemplate.send(userEventsTopic, user.getId(), eventJson))
        .then()
        .onErrorResume(ex -> {
            log.error("Error publishing event: {}", eventType, ex);
            return Mono.empty();
        });
    }
}
