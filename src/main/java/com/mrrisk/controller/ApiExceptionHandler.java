package com.mrrisk.controller;

import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String,Object> badRequest(Exception ex) {
        return Map.of("timestamp",Instant.now(),"status",400,"error","BAD_REQUEST","message",safe(ex));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String,Object> validation(Exception ex) {
        return Map.of("timestamp",Instant.now(),"status",400,"error","VALIDATION_ERROR","message",safe(ex));
    }
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String,Object> serverError(Exception ex) {
        return Map.of("timestamp",Instant.now(),"status",500,"error","ASSESSMENT_FAILED","message",safe(ex));
    }
    private String safe(Exception ex) { return ex.getMessage()==null?"Unexpected error":ex.getMessage(); }
}
