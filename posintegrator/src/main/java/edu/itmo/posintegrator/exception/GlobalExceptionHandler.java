package edu.itmo.posintegrator.exception;

import edu.itmo.posintegrator.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RestaurantNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(RestaurantNotFoundException e) {
        return buildError(HttpStatus.NOT_FOUND, "Restaurant Not Found", e.getMessage());
    }

    @ExceptionHandler(RestaurantAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyExists(RestaurantAlreadyExistsException e) {
        return buildError(HttpStatus.CONFLICT, "Restaurant Already Exists", e.getMessage());
    }

    @ExceptionHandler(ExternalApiException.class)
    public ResponseEntity<ErrorResponse> handleExternalApi(ExternalApiException e) {
        return buildError(HttpStatus.BAD_GATEWAY, "External API Error", e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        String message = e.getMostSpecificCause().getMessage();
        log.error("DataIntegrityViolation: {}", message);

        if (message.contains("unique constraint") || message.contains("уже существует")) {
            return buildError(HttpStatus.CONFLICT, "Duplicate Entry",
                    "Ресторан с таким external_id уже существует");
        }

        return buildError(HttpStatus.BAD_REQUEST, "Data Integrity Error",
                "Нарушение целостности данных");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception e) {
        log.error("Необработанная ошибка", e);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
                "Произошла неожиданная ошибка: " + e.getMessage());
    }

    private ResponseEntity<ErrorResponse> buildError(HttpStatus status, String error, String message) {
        ErrorResponse errorResponse = new ErrorResponse(
                status.value(),
                error,
                message
        );
        return ResponseEntity.status(status).body(errorResponse);
    }
}