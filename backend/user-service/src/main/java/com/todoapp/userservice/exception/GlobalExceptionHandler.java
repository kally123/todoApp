package com.todoapp.userservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class GlobalExceptionHandler implements WebExceptionHandler {
    
    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        var response = exchange.getResponse();
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        if (ex instanceof UserNotFoundException) {
            response.setStatusCode(HttpStatus.NOT_FOUND);
            return writeErrorResponse(response, "User not found", ex.getMessage());
        } else if (ex instanceof UserAlreadyExistsException) {
            response.setStatusCode(HttpStatus.CONFLICT);
            return writeErrorResponse(response, "User already exists", ex.getMessage());
        } else if (ex instanceof InvalidCredentialsException) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return writeErrorResponse(response, "Authentication failed", ex.getMessage());
        } else if (ex instanceof IllegalArgumentException) {
            response.setStatusCode(HttpStatus.BAD_REQUEST);
            return writeErrorResponse(response, "Invalid request", ex.getMessage());
        } else {
            log.error("Unhandled exception", ex);
            response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
            return writeErrorResponse(response, "Internal server error", "An unexpected error occurred");
        }
    }
    
    private Mono<Void> writeErrorResponse(org.springframework.http.server.reactive.ServerHttpResponse response, 
                                          String error, String message) {
        String json = String.format("{\"error\":\"%s\",\"message\":\"%s\"}", error, message);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        var buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }
}
