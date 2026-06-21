package com.secmos.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException ex, Model model) {
        logger.error("Resource not found: {}", ex.getMessage());
        model.addAttribute("error", ex.getMessage());
        return "error/404";
    }
    
    @ExceptionHandler(UnauthorizedException.class)
    public String handleUnauthorized(UnauthorizedException ex, Model model) {
        logger.error("Unauthorized access: {}", ex.getMessage());
        model.addAttribute("error", ex.getMessage());
        return "error/403";
    }
    
    @ExceptionHandler(Exception.class)
    public String handleGeneric(Exception ex, Model model) {
        logger.error("Unexpected error: ", ex);
        model.addAttribute("error", "An unexpected error occurred. Please try again.");
        return "error/500";
    }
}