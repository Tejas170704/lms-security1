package com.lms.security.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.util.stream.Collectors;
import org.slf4j.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ApiError> api(ApiException e, HttpServletRequest r) {
        return body(e.getStatus(), e.getMessage(), r);
    }
    // thrown by @PreAuthorize
    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ApiError> denied(HttpServletRequest r) {
        return body(HttpStatus.FORBIDDEN, "You do not have permission to access this resource", r);
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiError> conflict(HttpServletRequest r) {
        return body(HttpStatus.CONFLICT, "Request conflicts with existing data", r);
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> other(Exception e, HttpServletRequest r) {
        log.error("Unhandled error", e);
        return body(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", r);
    }
    // validation errors, bad JSON, 404, 405 and other Spring MVC errors use the same shape
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception e, Object ignored, HttpHeaders headers,
                                                             HttpStatusCode code, WebRequest request) {
        HttpStatus status = HttpStatus.valueOf(code.value());
        String message = e instanceof MethodArgumentNotValidException v
                ? v.getBindingResult().getFieldErrors().stream()
                    .map(f -> f.getField() + ": " + f.getDefaultMessage()).collect(Collectors.joining("; "))
                : status.getReasonPhrase();
        String path = ((ServletWebRequest) request).getRequest().getRequestURI();
        return new ResponseEntity<>(ApiError.of(status, message, path), headers, status);
    }
    private ResponseEntity<ApiError> body(HttpStatus s, String m, HttpServletRequest r) {
        return ResponseEntity.status(s).body(ApiError.of(s, m, r.getRequestURI()));
    }
}
