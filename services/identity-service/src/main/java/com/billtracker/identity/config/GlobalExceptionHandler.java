package com.billtracker.identity.config;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, String>> handleValidationException(
    MethodArgumentNotValidException exception) {

    String message = exception.getBindingResult()
      .getFieldErrors()
      .stream()
      .findFirst()
      .map(error -> error.getField() + ": " + error.getDefaultMessage())
      .orElse("Invalid request");

    return ResponseEntity
      .status(HttpStatus.BAD_REQUEST)
      .body(Map.of("error", message));
  }

  @ExceptionHandler(BadCredentialsException.class)
  public ResponseEntity<Map<String, String>> handleBadCredentials(
    BadCredentialsException exception) {

    return ResponseEntity
      .status(HttpStatus.UNAUTHORIZED)
      .body(Map.of("error", "Invalid email or password"));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> handleIllegalArgument(
    IllegalArgumentException exception) {

    return ResponseEntity
      .status(HttpStatus.CONFLICT)
      .body(Map.of("error", exception.getMessage()));
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<Map<String, String>> handleDataIntegrityViolation(
    DataIntegrityViolationException exception) {

    return ResponseEntity
      .status(HttpStatus.CONFLICT)
      .body(Map.of("error", "A record with that information already exists"));
  }
}
