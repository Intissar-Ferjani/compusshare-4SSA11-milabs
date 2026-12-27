package com.campusshare.user.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatusCode;

import java.time.LocalDateTime;
import java.util.List;

/** Format unique de toutes les réponses d'erreur du service. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(int status, String message, LocalDateTime timestamp, List<String> errors) {

    public static ApiError of(HttpStatusCode status, String message) {
        return of(status, message, null);
    }

    public static ApiError of(HttpStatusCode status, String message, List<String> errors) {
        return new ApiError(status.value(), message, LocalDateTime.now(), errors);
    }
}
