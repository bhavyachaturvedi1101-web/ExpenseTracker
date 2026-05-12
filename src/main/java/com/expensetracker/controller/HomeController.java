package com.expensetracker.controller;

import com.expensetracker.dto.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public ResponseEntity<ApiResponse<Map<String, String>>> home() {
        Map<String, String> data = Map.of(
                "service", "Expense Tracker API",
                "status", "UP",
                "basePath", "/api"
        );
        return ResponseEntity.ok(
                ApiResponse.success(data, "Expense Tracker API is running")
        );
    }
}
