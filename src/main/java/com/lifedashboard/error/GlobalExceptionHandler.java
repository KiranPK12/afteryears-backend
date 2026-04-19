package com.lifedashboard.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex,
      HttpServletRequest req) {
    log.warn("Validation failed on {} {}: {}", req.getMethod(), req.getRequestURI(),
        ex.getMessage());
    List<ApiError.FieldError> fields = ex.getBindingResult().getFieldErrors().stream()
        .map(fe -> new ApiError.FieldError(fe.getField(), fe.getDefaultMessage()))
        .collect(Collectors.toList());
    ApiError body = new ApiError(Instant.now(), HttpStatus.BAD_REQUEST.value(),
        HttpStatus.BAD_REQUEST.getReasonPhrase(), "Validation failed", fields);
    return ResponseEntity.badRequest().body(body);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ApiError> handleConstraint(ConstraintViolationException ex,
      HttpServletRequest req) {
    log.warn("Constraint violation on {} {}: {}", req.getMethod(), req.getRequestURI(),
        ex.getMessage());
    List<ApiError.FieldError> fields = ex.getConstraintViolations().stream()
        .map(cv -> new ApiError.FieldError(cv.getPropertyPath().toString(), cv.getMessage()))
        .collect(Collectors.toList());
    ApiError body = new ApiError(Instant.now(), HttpStatus.BAD_REQUEST.value(),
        HttpStatus.BAD_REQUEST.getReasonPhrase(), "Validation failed", fields);
    return ResponseEntity.badRequest().body(body);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiError> handleNotReadable(HttpMessageNotReadableException ex,
      HttpServletRequest req) {
    log.warn("Unreadable HTTP message on {} {}: {}", req.getMethod(), req.getRequestURI(),
        ex.getMessage());
    ApiError body = new ApiError(Instant.now(), HttpStatus.BAD_REQUEST.value(),
        HttpStatus.BAD_REQUEST.getReasonPhrase(), "Malformed request body", List.of());
    return ResponseEntity.badRequest().body(body);
  }

  @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
  public ResponseEntity<ApiError> handleMediaType(HttpMediaTypeNotSupportedException ex,
      HttpServletRequest req) {
    log.warn("Unsupported media type on {} {}: {}", req.getMethod(), req.getRequestURI(),
        ex.getMessage());
    ApiError body = new ApiError(Instant.now(), HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(),
        HttpStatus.UNSUPPORTED_MEDIA_TYPE.getReasonPhrase(), ex.getMessage(), List.of());
    return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(body);
  }

  @ExceptionHandler(Auth0IntegrationException.class)
  public ResponseEntity<ApiError> handleAuth0Integration(Auth0IntegrationException ex,
      HttpServletRequest req) {
    log.error("Auth0 integration error on {} {}: {}", req.getMethod(), req.getRequestURI(),
        ex.getMessage(), ex);
    ApiError body = new ApiError(Instant.now(), HttpStatus.BAD_GATEWAY.value(),
        HttpStatus.BAD_GATEWAY.getReasonPhrase(), ex.getMessage(), List.of());
    return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(body);
  }

  @ExceptionHandler(BadRequestException.class)
  public ResponseEntity<ApiError> handleBadRequest(BadRequestException ex, HttpServletRequest req) {
    log.warn("Bad request on {} {}: {}", req.getMethod(), req.getRequestURI(), ex.getMessage());
    ApiError body = new ApiError(Instant.now(), HttpStatus.BAD_REQUEST.value(),
        HttpStatus.BAD_REQUEST.getReasonPhrase(), ex.getMessage(), List.of());
    return ResponseEntity.badRequest().body(body);
  }

  @ExceptionHandler(DataAccessException.class)
  public ResponseEntity<ApiError> handleDataAccess(DataAccessException ex, HttpServletRequest req) {
    log.error("Data access error on {} {}: {}", req.getMethod(), req.getRequestURI(),
        ex.getMessage(), ex);
    ApiError body = new ApiError(Instant.now(), HttpStatus.SERVICE_UNAVAILABLE.value(),
        HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase(), "Database operation failed", List.of());
    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex,
      HttpServletRequest req) {
    log.warn("Access denied on {} {}: {}", req.getMethod(), req.getRequestURI(), ex.getMessage());
    ApiError body = new ApiError(Instant.now(), HttpStatus.FORBIDDEN.value(),
        HttpStatus.FORBIDDEN.getReasonPhrase(), ex.getMessage(), List.of());
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
  }

  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<ApiError> handleNotFound(NoResourceFoundException ex,
      HttpServletRequest req) {
    log.debug("Not found: {} {}", req.getMethod(), req.getRequestURI());
    ApiError body = new ApiError(Instant.now(), HttpStatus.NOT_FOUND.value(),
        HttpStatus.NOT_FOUND.getReasonPhrase(), ex.getMessage(), List.of());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest req) {
    log.error("Unhandled exception on {} {} (contentType={}): {}", req.getMethod(),
        req.getRequestURI(), req.getContentType(), ex.toString(), ex);
    ApiError body = new ApiError(Instant.now(), HttpStatus.INTERNAL_SERVER_ERROR.value(),
        HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(), "Unexpected error", List.of());
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
  }
}
