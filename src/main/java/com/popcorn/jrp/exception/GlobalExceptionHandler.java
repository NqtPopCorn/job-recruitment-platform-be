package com.popcorn.jrp.exception;

import com.popcorn.jrp.domain.response.ApiDataResponse;
import com.popcorn.jrp.domain.response.ApiNoDataResponse;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(NotFoundException.class)
        public ResponseEntity<ApiNoDataResponse> handleNotFoundException(NotFoundException e) {
                return ResponseEntity.status(404)
                                .body(ApiNoDataResponse.builder()
                                                .statusCode(404)
                                                .message(e.getMessage())
                                                .build());
        }

        @ExceptionHandler(BadRequestException.class)
        public ResponseEntity<ApiNoDataResponse> handleBadRequestException(BadRequestException e) {
                return ResponseEntity.status(400)
                                .body(ApiNoDataResponse.builder()
                                                .statusCode(400)
                                                .message(e.getMessage())
                                                .build());
        }

        @ExceptionHandler(CustomException.class)
        public ResponseEntity<ApiDataResponse<Object>> handleCustomException(CustomException e) {
                return ResponseEntity.status(e.getStatus())
                                .body(ApiDataResponse.builder()
                                                .statusCode(e.getStatus().value())
                                                .message(e.getMessage())
                                                .data(e.getDetails())
                                                .build());
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ApiNoDataResponse> handleIllegalArgumentException(IllegalArgumentException e) {
                return ResponseEntity.status(400)
                                .body(ApiNoDataResponse.builder()
                                                .statusCode(400)
                                                .message(e.getMessage())
                                                .build());
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiDataResponse<Object>> handleValidationExceptions(
                        MethodArgumentNotValidException ex) {

                Map<String, String> errors = new HashMap<>();
                ex.getBindingResult().getAllErrors().forEach(error -> {
                        String fieldName = ((FieldError) error).getField();
                        String message = error.getDefaultMessage();
                        errors.put(fieldName, message);
                });

                return ResponseEntity.badRequest().body(
                                ApiDataResponse.builder()
                                                .statusCode(HttpStatus.BAD_REQUEST.value())
                                                .message("Validation failed")
                                                .data(errors)
                                                .build());
        }

}
