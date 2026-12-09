package fr.agripartage.api.common.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Format JSON standard renvoyé lors d'une erreur API.
 */
public record ApiError(
        int status,
        String error,
        String message,
        LocalDateTime timestamp,
        Map<String, String> details
) {
    public ApiError(int status, String error, String message) {
        this(status, error, message, LocalDateTime.now(), Map.of());
    }
}
