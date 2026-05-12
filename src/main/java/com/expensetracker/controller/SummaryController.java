package com.expensetracker.controller;

import com.expensetracker.dto.response.ApiResponse;
import com.expensetracker.dto.response.BudgetSummaryResponse;
import com.expensetracker.service.SummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/summary")
@RequiredArgsConstructor
public class SummaryController {

    private final SummaryService summaryService;

    /**
     * GET /api/users/{userId}/summary — Monthly budget summary per category.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<BudgetSummaryResponse>>> getMonthlySummary(
            @PathVariable Long userId) {
        List<BudgetSummaryResponse> summary = summaryService.getMonthlySummary(userId);
        return ResponseEntity.ok(
                ApiResponse.success(summary, "Monthly budget summary retrieved successfully")
        );
    }
}
