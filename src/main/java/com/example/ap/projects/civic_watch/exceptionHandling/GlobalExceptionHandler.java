package com.example.ap.projects.civic_watch.exceptionHandling;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.ModelAndView;

@RestControllerAdvice
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserAccountAlreadyExistsException.class)
    public ResponseEntity<String> handleUserAccountAlreadyExistsException(UserAccountAlreadyExistsException ex) {
        return ResponseEntity.status(409).body(ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDeniedException(AccessDeniedException ex) {
        ModelAndView modelAndView = new ModelAndView("redirect:/dashboard?error=" + 
            java.net.URLEncoder.encode("Access Denied: " + ex.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
        return modelAndView;
    }
}
