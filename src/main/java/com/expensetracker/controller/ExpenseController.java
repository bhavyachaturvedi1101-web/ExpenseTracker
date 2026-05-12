package com.expensetracker.controller;

import com.expensetracker.dto.request.ExpenseRequest;
import com.expensetracker.dto.response.ApiResponse;
import com.expensetracker.dto.response.ExpenseResponse;
import com.expensetracker.dto.response.PagedResponse;
import com.expensetracker.service.ExpenseService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/users/{userId}/expenses")
@RequiredArgsConstructor
@Validated
public class ExpenseController {

    private final ExpenseService expenseService;

    /**
     * POST /api/users/{userId}/expenses — Add a new expense.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ExpenseResponse>> createExpense(
            @PathVariable Long userId,
            @Valid @RequestBody ExpenseRequest request) {
        ExpenseResponse expense = expenseService.createExpense(userId, request);
        return new ResponseEntity<>(
                ApiResponse.created(expense, "Expense created successfully"),
                HttpStatus.CREATED
        );
    }

    /**
     * GET /api/users/{userId}/expenses — List expenses (paginated & sortable).
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ExpenseResponse>>> getExpenses(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        PagedResponse<ExpenseResponse> expenses = expenseService.getExpenses(userId, page, size, sortBy, direction);
        return ResponseEntity.ok(
                ApiResponse.success(expenses, "Expenses retrieved successfully")
        );
    }

    /**
     * GET /api/users/{userId}/expenses/{id} — Get a specific expense by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExpenseResponse>> getExpenseById(
            @PathVariable Long userId,
            @PathVariable Long id) {
        ExpenseResponse expense = expenseService.getExpenseById(userId, id);
        return ResponseEntity.ok(
                ApiResponse.success(expense, "Expense retrieved successfully")
        );
    }

    /**
     * PUT /api/users/{userId}/expenses/{id} — Update an expense.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ExpenseResponse>> updateExpense(
            @PathVariable Long userId,
            @PathVariable Long id,
            @Valid @RequestBody ExpenseRequest request) {
        ExpenseResponse expense = expenseService.updateExpense(userId, id, request);
        return ResponseEntity.ok(
                ApiResponse.success(expense, "Expense updated successfully")
        );
    }

    /**
     * DELETE /api/users/{userId}/expenses/{id} — Delete an expense.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(
            @PathVariable Long userId,
            @PathVariable Long id) {
        expenseService.deleteExpense(userId, id);
        return ResponseEntity.ok(
                ApiResponse.success(null, "Expense deleted successfully")
        );
    }

    /**
     * GET /api/users/{userId}/expenses/search — Filter expenses by category, date, amount.
     * All parameters are optional and can be combined.
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<ExpenseResponse>>> searchExpenses(
            @PathVariable Long userId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        PagedResponse<ExpenseResponse> results = expenseService.searchExpenses(
                userId, categoryId, startDate, endDate, minAmount, maxAmount,
                page, size, sortBy, direction
        );
        return ResponseEntity.ok(
                ApiResponse.success(results, "Search results retrieved successfully")
        );
    }
}
