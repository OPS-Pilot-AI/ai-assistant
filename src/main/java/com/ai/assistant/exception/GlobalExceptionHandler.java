package com.ai.assistant.exception;

import com.ai.assistant.dto.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(InvestigationException.class)
    public ResponseEntity<ApiResponse<Void>> handle(InvestigationException ex){return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error(ex.getMessage(),null));}
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> invalid(IllegalArgumentException ex){return ResponseEntity.badRequest().body(ApiResponse.error(ex.getMessage(),null));}
}
