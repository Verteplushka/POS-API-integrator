package edu.itmo.posintegrator.exception;

import edu.itmo.posintegrator.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;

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

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleJsonParseError(HttpMessageNotReadableException e) {
        String message = "Неверный формат запроса. Проверьте типы полей.";

        if (e.getMessage() != null && e.getMessage().contains("Cannot deserialize")) {
            message = "Ошибка формата данных: " + extractFieldError(e.getMessage());
        }

        return buildError(HttpStatus.BAD_REQUEST, "Bad Request", message);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        String message = String.format("Неверный тип параметра '%s'. Ожидался %s",
                e.getName(), e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "правильный тип");

        return buildError(HttpStatus.BAD_REQUEST, "Invalid Parameter Type", message);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException e) {
        return buildError(HttpStatus.BAD_REQUEST, "Bad Request", e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException e) {
        return buildError(HttpStatus.CONFLICT, "Duplicate Entry",
                "Ресторан с таким external_id уже существует");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception e) {
        log.error("Необработанная ошибка", e);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
                "Произошла неожиданная ошибка");
    }

    private ResponseEntity<ErrorResponse> buildError(HttpStatus status, String error, String message) {
        ErrorResponse errorResponse = new ErrorResponse(
                status.value(),
                error,
                message
        );
        return ResponseEntity.status(status).body(errorResponse);
    }

    private String extractFieldError(String originalMessage) {
        try {
            if (originalMessage.contains("from String")) {
                return originalMessage.substring(originalMessage.indexOf("from String"));
            }
        } catch (Exception ignored) {
            log.error("ExtractFieldError occurred");
        }
        return "Неверный формат запроса";
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException e) {
        return buildError(HttpStatus.UNAUTHORIZED, "Authentication Error", e.getMessage());
    }
}