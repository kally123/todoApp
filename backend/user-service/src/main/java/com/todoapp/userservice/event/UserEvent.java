package com.todoapp.userservice.event;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Value
@Builder
public class UserEvent {
    
    String eventId;
    String eventType;
    LocalDateTime eventTime;
    String source;
    String subject;
    String dataVersion;
    UserEventData data;
    UserEventMetadata metadata;
    
    @Value
    @Builder
    public static class UserEventData {
        String userId;
        String email;
        String firstName;
        String lastName;
        String role;
    }
    
    @Value
    @Builder
    public static class UserEventMetadata {
        String correlationId;
        String causationId;
        String userId;
    }
}
