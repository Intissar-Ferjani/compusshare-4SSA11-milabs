package tn.esprit.exchangeservice.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.oauth2.core.OAuth2AuthorizationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> notFound(ResourceNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ErrorResponse> forbidden(ForbiddenException ex) {
        return build(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    /** Invalid state transition (e.g. accepting an exchange that is already DONE). */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> conflict(IllegalStateException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler({BadRequestException.class, IllegalArgumentException.class})
    public ResponseEntity<ErrorResponse> badRequest(RuntimeException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return build(HttpStatus.BAD_REQUEST, msg);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErrorResponse> missingHeader(MissingRequestHeaderException ex) {
        return build(HttpStatus.UNAUTHORIZED, "Missing header: " + ex.getHeaderName());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> unreadable(Exception ex) {
        return build(HttpStatus.BAD_REQUEST, "Malformed request: " + ex.getMessage());
    }

    @ExceptionHandler(FeignException.Unauthorized.class)
    public ResponseEntity<ErrorResponse> feignUnauthorized(FeignException.Unauthorized ex) {
        return build(HttpStatus.UNAUTHORIZED, "Remote unauthorized: " + ex.getMessage());
    }

    @ExceptionHandler(FeignException.Forbidden.class)
    public ResponseEntity<ErrorResponse> feignForbidden(FeignException.Forbidden ex) {
        return build(HttpStatus.FORBIDDEN, "Remote forbidden: " + ex.getMessage());
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<ErrorResponse> feignNotFound(FeignException.NotFound ex) {
        return build(HttpStatus.NOT_FOUND, "Remote resource not found: " + ex.getMessage());
    }

    @ExceptionHandler(FeignException.BadRequest.class)
    public ResponseEntity<ErrorResponse> feignBadRequest(FeignException.BadRequest ex) {
        return build(HttpStatus.BAD_REQUEST, "Remote validation error: " + ex.getMessage());
    }

    @ExceptionHandler(FeignException.Conflict.class)
    public ResponseEntity<ErrorResponse> feignConflict(FeignException.Conflict ex) {
        return build(HttpStatus.CONFLICT, "Remote conflict: " + ex.getMessage());
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<ErrorResponse> feignDecode(DecodeException ex) {
        return build(HttpStatus.BAD_GATEWAY, "Invalid response from remote service: " + ex.getMessage());
    }

    @ExceptionHandler({RetryableException.class, FeignException.class})
    public ResponseEntity<ErrorResponse> feignUnavailable(FeignException ex) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, "Remote service unavailable: " + ex.getMessage());
    }

    /** Keycloak est arrêté ou refuse le compte du service. */
    @ExceptionHandler(OAuth2AuthorizationException.class)
    public ResponseEntity<ErrorResponse> serviceTokenUnavailable(OAuth2AuthorizationException ex) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, "Service token unavailable: " + ex.getError().getErrorCode());
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(status.value(), status.getReasonPhrase(), message));
    }
}
