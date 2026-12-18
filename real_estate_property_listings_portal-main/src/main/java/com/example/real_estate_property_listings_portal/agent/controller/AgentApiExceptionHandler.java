package com.example.real_estate_property_listings_portal.agent.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice(assignableTypes = AgentApiController.class)
public class AgentApiExceptionHandler {

    public record ApiError(
            int status,
            String message,
            Map<String, String> errors
    ) {
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(
            MethodArgumentNotValidException exception
    ) {
        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage() == null
                                ? "Invalid value."
                                : error.getDefaultMessage()
                )
        );

        return ResponseEntity.badRequest().body(
                new ApiError(400, "Please check the form fields.", errors)
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> invalidArgument(
            IllegalArgumentException exception
    ) {
        return error(400, exception.getMessage());
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ApiError> invalidRequest(Exception exception) {
        return error(400, "Invalid request. Check the submitted values.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> forbidden(AccessDeniedException exception) {
        return error(403, exception.getMessage());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> responseStatus(
            ResponseStatusException exception
    ) {
        return error(
                exception.getStatusCode().value(),
                exception.getReason() == null
                        ? "The request could not be completed."
                        : exception.getReason()
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> databaseConflict(
            DataIntegrityViolationException exception
    ) {
        return error(
                409,
                "The change conflicts with existing records. "
                        + "An account can have only one agent profile, "
                        + "and referenced profiles cannot be deleted."
        );
    }

    private ResponseEntity<ApiError> error(int status, String message) {
        return ResponseEntity.status(status)
                .body(new ApiError(status, message, Map.of()));
    }
}