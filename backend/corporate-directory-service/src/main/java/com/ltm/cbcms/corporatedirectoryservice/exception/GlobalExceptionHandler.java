package com.ltm.cbcms.corporatedirectoryservice.exception;

import com.ltm.cbcms.corporatedirectoryservice.service.CorporateNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CorporateNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            CorporateNotFoundException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "timestamp", Instant.now().toString(),
                        "status", 404,
                        "code", "CORPORATE_NOT_FOUND",
                        "message", ex.getMessage(),
                        "correlationId", UUID.randomUUID().toString(),
                        "fieldErrors", List.of()
                ));
    }
}