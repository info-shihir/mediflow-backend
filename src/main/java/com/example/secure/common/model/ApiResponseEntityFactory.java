package com.example.secure.common.model;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class ApiResponseEntityFactory {

    public <T> ResponseEntity<ApiResponse<T>> saveResponse(String message, T data) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(data, message));
    }

    public <T> ResponseEntity<ApiResponse<T>> updateResponse(String message, T data) {
        return ResponseEntity.ok(ApiResponse.ok(data, message));
    }

    public ResponseEntity<ApiResponse<String>> deleteResponse() {
        return ResponseEntity.ok(ApiResponse.ok("deleted", "Deleted successfully."));
    }

    public <T> ResponseEntity<ApiResponse<T>> getResponse(T data) {
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    public <T> ResponseEntity<ApiResponse<T>> getResponse(String message, T data) {
        return ResponseEntity.ok(ApiResponse.ok(data, message));
    }
}
