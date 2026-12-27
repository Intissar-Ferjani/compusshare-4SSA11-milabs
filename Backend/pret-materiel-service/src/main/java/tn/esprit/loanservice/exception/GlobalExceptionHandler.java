package tn.esprit.loanservice.exception;

import feign.FeignException;
import feign.RetryableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
 private static final Logger log=LoggerFactory.getLogger(GlobalExceptionHandler.class);
 @ExceptionHandler(ResourceNotFoundException.class) public ResponseEntity<ErrorResponse> notFound(ResourceNotFoundException e){return build(HttpStatus.NOT_FOUND,e.getMessage());}
 @ExceptionHandler(ForbiddenException.class) public ResponseEntity<ErrorResponse> forbidden(ForbiddenException e){return build(HttpStatus.FORBIDDEN,e.getMessage());}
 @ExceptionHandler(IllegalStateException.class) public ResponseEntity<ErrorResponse> conflict(IllegalStateException e){return build(HttpStatus.CONFLICT,e.getMessage());}
 @ExceptionHandler({BadRequestException.class,IllegalArgumentException.class}) public ResponseEntity<ErrorResponse> badRequest(RuntimeException e){return build(HttpStatus.BAD_REQUEST,e.getMessage());}
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException e){String m=e.getBindingResult().getFieldErrors().stream().map(x->x.getField()+": "+x.getDefaultMessage()).collect(Collectors.joining("; "));return build(HttpStatus.BAD_REQUEST,m);}
 @ExceptionHandler(MissingRequestHeaderException.class) public ResponseEntity<ErrorResponse> missingHeader(MissingRequestHeaderException e){return build(HttpStatus.UNAUTHORIZED,"Missing header: "+e.getHeaderName());}
 @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class}) public ResponseEntity<ErrorResponse> unreadable(Exception e){return build(HttpStatus.BAD_REQUEST,"Requête invalide : "+e.getMessage());}
 @ExceptionHandler(PaymentRequiredException.class) public ResponseEntity<ErrorResponse> paymentRequired(PaymentRequiredException e){return build(HttpStatus.PAYMENT_REQUIRED,e.getMessage());}

 // ---- Erreurs des appels synchrones (OpenFeign) ----

 /** Service arrêté, trop lent ou absent d'Eureka. */
 @ExceptionHandler({RetryableException.class,FeignException.ServiceUnavailable.class})
 public ResponseEntity<ErrorResponse> remoteUnavailable(FeignException e){
  log.warn("Service distant indisponible : {}",e.getMessage());
  return build(HttpStatus.SERVICE_UNAVAILABLE,"Service "+remoteService(e)+" indisponible, réessayez plus tard.");
 }
 /** user-service refuse un JWT absent, invalide ou expiré. */
 @ExceptionHandler({FeignException.Unauthorized.class,FeignException.Forbidden.class})
 public ResponseEntity<ErrorResponse> remoteUnauthorized(FeignException e){
  return build(HttpStatus.UNAUTHORIZED,"Accès refusé par "+remoteService(e)+" : jeton JWT absent, invalide ou expiré.");
 }
 /** Réponse illisible (DecodeException) ou erreur inattendue du service distant. */
 @ExceptionHandler(FeignException.class)
 public ResponseEntity<ErrorResponse> remoteError(FeignException e){
  log.error("Réponse inattendue du service distant",e);
  return build(HttpStatus.BAD_GATEWAY,"Réponse invalide du service "+remoteService(e)+".");
 }
 private String remoteService(FeignException e){return e.request()==null?"distant":e.request().requestTemplate().feignTarget().name();}

 private ResponseEntity<ErrorResponse> build(HttpStatus s,String m){return ResponseEntity.status(s).body(ErrorResponse.of(s.value(),s.getReasonPhrase(),m));}
}
