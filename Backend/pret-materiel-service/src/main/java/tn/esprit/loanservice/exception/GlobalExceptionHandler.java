package tn.esprit.loanservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
 @ExceptionHandler(ResourceNotFoundException.class) public ResponseEntity<ErrorResponse> notFound(ResourceNotFoundException e){return build(HttpStatus.NOT_FOUND,e.getMessage());}
 @ExceptionHandler(ForbiddenException.class) public ResponseEntity<ErrorResponse> forbidden(ForbiddenException e){return build(HttpStatus.FORBIDDEN,e.getMessage());}
 @ExceptionHandler(IllegalStateException.class) public ResponseEntity<ErrorResponse> conflict(IllegalStateException e){return build(HttpStatus.CONFLICT,e.getMessage());}
 @ExceptionHandler({BadRequestException.class,IllegalArgumentException.class}) public ResponseEntity<ErrorResponse> badRequest(RuntimeException e){return build(HttpStatus.BAD_REQUEST,e.getMessage());}
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException e){String m=e.getBindingResult().getFieldErrors().stream().map(x->x.getField()+": "+x.getDefaultMessage()).collect(Collectors.joining("; "));return build(HttpStatus.BAD_REQUEST,m);}
 @ExceptionHandler(MissingRequestHeaderException.class) public ResponseEntity<ErrorResponse> missingHeader(MissingRequestHeaderException e){return build(HttpStatus.UNAUTHORIZED,"Missing header: "+e.getHeaderName());}
 @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class}) public ResponseEntity<ErrorResponse> unreadable(Exception e){return build(HttpStatus.BAD_REQUEST,"Requête invalide : "+e.getMessage());}
 private ResponseEntity<ErrorResponse> build(HttpStatus s,String m){return ResponseEntity.status(s).body(ErrorResponse.of(s.value(),s.getReasonPhrase(),m));}
}
