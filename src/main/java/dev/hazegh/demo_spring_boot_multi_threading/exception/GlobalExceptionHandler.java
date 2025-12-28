package dev.hazegh.demo_spring_boot_multi_threading.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeoutException;

/**
 * Global exception handler for the application.
 * 
 * Handles exceptions from async operations and provides
 * consistent error responses.
 * 
 * Best Practices:
 * - Log exceptions for debugging
 * - Provide meaningful error messages
 * - Handle async-specific exceptions
 * - Return appropriate HTTP status codes
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle general exceptions.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGeneralException(
            Exception ex, WebRequest request) {
        
        log.error("Unhandled exception occurred", ex);
        
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("message", "An error occurred processing your request");
        body.put("error", ex.getMessage());
        body.put("path", request.getDescription(false));
        
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handle CompletionException (from CompletableFuture).
     */
    @ExceptionHandler(CompletionException.class)
    public ResponseEntity<Object> handleCompletionException(
            CompletionException ex, WebRequest request) {
        
        log.error("CompletionException in async operation", ex);
        
        // Unwrap the actual exception
        Throwable cause = ex.getCause();
        String message = cause != null ? cause.getMessage() : ex.getMessage();
        
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("message", "Async operation failed");
        body.put("error", message);
        body.put("type", "CompletionException");
        body.put("path", request.getDescription(false));
        
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handle TimeoutException.
     */
    @ExceptionHandler(TimeoutException.class)
    public ResponseEntity<Object> handleTimeoutException(
            TimeoutException ex, WebRequest request) {
        
        log.error("Operation timed out", ex);
        
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("message", "Operation timed out");
        body.put("error", ex.getMessage());
        body.put("type", "TimeoutException");
        body.put("path", request.getDescription(false));
        
        return new ResponseEntity<>(body, HttpStatus.REQUEST_TIMEOUT);
    }

    /**
     * Handle IllegalArgumentException.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> handleIllegalArgumentException(
            IllegalArgumentException ex, WebRequest request) {
        
        log.warn("Invalid argument provided", ex);
        
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("message", "Invalid request parameter");
        body.put("error", ex.getMessage());
        body.put("path", request.getDescription(false));
        
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle InterruptedException.
     */
    @ExceptionHandler(InterruptedException.class)
    public ResponseEntity<Object> handleInterruptedException(
            InterruptedException ex, WebRequest request) {
        
        log.error("Thread interrupted", ex);
        
        // Restore interrupted status
        Thread.currentThread().interrupt();
        
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("message", "Operation was interrupted");
        body.put("error", ex.getMessage());
        body.put("type", "InterruptedException");
        body.put("path", request.getDescription(false));
        
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handle RuntimeException.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Object> handleRuntimeException(
            RuntimeException ex, WebRequest request) {
        
        log.error("Runtime exception occurred", ex);
        
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("message", "A runtime error occurred");
        body.put("error", ex.getMessage());
        body.put("type", ex.getClass().getSimpleName());
        body.put("path", request.getDescription(false));
        
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

