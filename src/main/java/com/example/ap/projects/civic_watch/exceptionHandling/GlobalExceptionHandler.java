package com.example.ap.projects.civic_watch.exceptionHandling;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserAccountAlreadyExistsException.class)
    public ResponseEntity<String> handleUserAccountAlreadyExistsException(UserAccountAlreadyExistsException ex) {
        return ResponseEntity.status(409).body(ex.getMessage());
    }
}
