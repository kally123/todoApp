package com.todoapp.todoservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todoapp.todoservice.dto.TodoDto;
import com.todoapp.todoservice.event.TodoEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service for publishing todo events to Kafka
 * Following event-driven architecture guidelines with Kafka
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventPublisherService {
    
    private final ReactiveKafkaProducerTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    @Value("${kafka.topic.todo-events}")
    private String todoEventsTopic;
    
    /**
     * Publish TodoCreated event
     * Returns Mono for reactive chain
     */
    public Mono<Void> publishTodoCreated(TodoDto todo) {
        return publishEvent("todo.created.v1", todo)
            .doOnSuccess(v -> log.info("Published TodoCreated event for: {}", todo.getId()))
            .doOnError(ex -> log.error("Failed to publish TodoCreated event", ex));
    }
    
    /**
     * Publish TodoUpdated event
     */
    public Mono<Void> publishTodoUpdated(TodoDto todo) {
        return publishEvent("todo.updated.v1", todo)
            .doOnSuccess(v -> log.info("Published TodoUpdated event for: {}", todo.getId()))
            .doOnError(ex -> log.error("Failed to publish TodoUpdated event", ex));
    }
    
    /**
     * Publish TodoDeleted event
     */
    public Mono<Void> publishTodoDeleted(TodoDto todo) {
        return publishEvent("todo.deleted.v1", todo)
            .doOnSuccess(v -> log.info("Published TodoDeleted event for: {}", todo.getId()))
            .doOnError(ex -> log.error("Failed to publish TodoDeleted event", ex));
    }
    
    /**
     * Publish TodoCompleted event
     */
    public Mono<Void> publishTodoCompleted(TodoDto todo) {
        return publishEvent("todo.completed.v1", todo)
            .doOnSuccess(v -> log.info("Published TodoCompleted event for: {}", todo.getId()))
            .doOnError(ex -> log.error("Failed to publish TodoCompleted event", ex));
    }
    
    /**
     * Generic method to publish events
     */
    private Mono<Void> publishEvent(String eventType, TodoDto todo) {
        return Mono.fromCallable(() -> {
            TodoEvent event = TodoEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .eventTime(LocalDateTime.now())
                .source("todo-service")
                .subject("todo-" + todo.getId())
                .dataVersion("1.0")
                .data(TodoEvent.TodoEventData.builder()
                    .todoId(todo.getId())
                    .userId(todo.getUserId())
                    .title(todo.getTitle())
                    .description(todo.getDescription())
                    .status(todo.getStatus())
                    .priority(todo.getPriority())
                    .dueDate(todo.getDueDate())
                    .category(todo.getCategory())
                    .completed(todo.getCompleted())
                    .build())
                .metadata(TodoEvent.TodoEventMetadata.builder()
                    .correlationId(UUID.randomUUID().toString())
                    .causationId(UUID.randomUUID().toString())
                    .userId(todo.getUserId())
                    .build())
                .build();
            
            return objectMapper.writeValueAsString(event);
        })
        .flatMap(eventJson -> kafkaTemplate.send(todoEventsTopic, todo.getId(), eventJson))
        .then()
        .onErrorResume(ex -> {
            log.error("Error publishing event: {}", eventType, ex);
            return Mono.empty(); // Don't fail the main operation if event publishing fails
        });
    }
}
