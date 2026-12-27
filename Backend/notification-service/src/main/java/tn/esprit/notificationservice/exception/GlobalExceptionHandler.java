package tn.esprit.notificationservice.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> notFound(ResourceNotFoundException ex, HttpServletRequest req) { return build(HttpStatus.NOT_FOUND, ex.getMessage(), req); }
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ErrorResponse> forbidden(ForbiddenException ex, HttpServletRequest req) { return build(HttpStatus.FORBIDDEN, ex.getMessage(), req); }
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> badRequest(BadRequestException ex, HttpServletRequest req) { return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        String message = ex.getBindingResult().getFieldErrors().stream().map(e -> e.getField()+": "+e.getDefaultMessage()).findFirst().orElse("Données invalides");
        return build(HttpStatus.BAD_REQUEST, message, req);
    }
    @ExceptionHandler(FeignException.Unauthorized.class)
    public ResponseEntity<ErrorResponse> feignUnauthorized(FeignException.Unauthorized ex, HttpServletRequest req) { return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), req); }
    @ExceptionHandler(FeignException.Forbidden.class)
    public ResponseEntity<ErrorResponse> feignForbidden(FeignException.Forbidden ex, HttpServletRequest req) { return build(HttpStatus.FORBIDDEN, ex.getMessage(), req); }
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<ErrorResponse> feignNotFound(FeignException.NotFound ex, HttpServletRequest req) { return build(HttpStatus.NOT_FOUND, ex.getMessage(), req); }
    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<ErrorResponse> feignDecode(DecodeException ex, HttpServletRequest req) { return build(HttpStatus.BAD_GATEWAY, ex.getMessage(), req); }
    @ExceptionHandler({RetryableException.class, FeignException.class})
    public ResponseEntity<ErrorResponse> feignUnavailable(FeignException ex, HttpServletRequest req) { return build(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), req); }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> internal(Exception ex, HttpServletRequest req) { return build(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage()==null?"Erreur interne":ex.getMessage(), req); }
    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, HttpServletRequest req) {
        return ResponseEntity.status(status).body(new ErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(), message, req.getRequestURI()));
    }
}
