package trustAndSafety.infrastructure.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import trustAndSafety.infrastructure.didit.exception.InvalidWebhookSignatureException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidWebhookSignatureException.class)
    public ResponseEntity<String> handleInvalidWebhookSignature(
            InvalidWebhookSignatureException exception) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(exception.getMessage());
    }
}

/**
 * Más adelante
 * 
 * Más adelante probablemente no devuelvas un String.
 * 
 * Vas a tener un DTO como:
 * 
 * public record ApiErrorResponse(
 * String code,
 * String message) {
 * }
 * 
 * Y responderás algo así:
 * 
 * {
 * "code": "INVALID_WEBHOOK_SIGNATURE",
 * "message": "Invalid webhook signature"
 * }
 * 
 * Eso es mucho más profesional para una API pública.
 */