package com.epam.microservices.songservice.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.DatabindException;

@RestControllerAdvice
class SongExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(SongExceptionHandler.class);

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<ApiError> unsupportedMediaType(HttpMediaTypeNotSupportedException exception) {
        return response(HttpStatus.BAD_REQUEST, "Content-Type must be application/json", null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> validationError(MethodArgumentNotValidException exception) {
        Map<String, String> details = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> details.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return response(HttpStatus.BAD_REQUEST, "Validation error", details);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> unreadableBody(HttpMessageNotReadableException exception) {
        if (exception.getCause() instanceof DatabindException error && !error.getPath().isEmpty()) {
            String field = error.getPath().getFirst().getPropertyName();
            if (field != null) {
                String message = field.equals("id") ? "ID must be a positive integer" : "Value must be a string";
                return response(HttpStatus.BAD_REQUEST, "Validation error", Map.of(field, message));
            }
        }
        return response(HttpStatus.BAD_REQUEST, "Request body must contain valid song metadata JSON", null);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    ResponseEntity<ApiError> missingParameter(MissingServletRequestParameterException exception) {
        return response(HttpStatus.BAD_REQUEST, "Missing required parameter: " + exception.getParameterName(), null);
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ApiError> serviceError(ResponseStatusException exception) {
        return response(exception.getStatusCode(), exception.getReason(), null);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> unexpectedError(Exception exception) {
        if (exception instanceof ErrorResponse error && !error.getStatusCode().is5xxServerError()) {
            return response(error.getStatusCode(), error.getBody().getTitle(), null);
        }
        LOG.error("Song request failed", exception);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", null);
    }

    private ResponseEntity<ApiError> response(HttpStatusCode status, String message, Map<String, String> details) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON)
                .body(new ApiError(message, Integer.toString(status.value()), details));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    record ApiError(String errorMessage, String errorCode, Map<String, String> details) {}
}
