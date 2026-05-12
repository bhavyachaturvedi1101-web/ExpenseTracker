package com.expensetracker.controller;

import com.expensetracker.dto.request.CategoryRequest;
import com.expensetracker.dto.response.ApiResponse;
import com.expensetracker.dto.response.CategoryResponse;
import com.expensetracker.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * POST /api/users/{userId}/categories — Create a new category for a user.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
            @PathVariable Long userId,
            @Valid @RequestBody CategoryRequest request) {
        CategoryResponse category = categoryService.createCategory(userId, request);
        return new ResponseEntity<>(
                ApiResponse.created(category, "Category created successfully"),
                HttpStatus.CREATED
        );
    }

    /**
     * GET /api/users/{userId}/categories — List all categories for a user.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategories(@PathVariable Long userId) {
        List<CategoryResponse> categories = categoryService.getCategories(userId);
        return ResponseEntity.ok(
                ApiResponse.success(categories, "Categories retrieved successfully")
        );
    }

    /**
     * PUT /api/users/{userId}/categories/{id} — Update category name or budget.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @PathVariable Long userId,
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        CategoryResponse category = categoryService.updateCategory(userId, id, request);
        return ResponseEntity.ok(
                ApiResponse.success(category, "Category updated successfully")
        );
    }

    /**
     * DELETE /api/users/{userId}/categories/{id} — Delete a category (no expenses allowed).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @PathVariable Long userId,
            @PathVariable Long id) {
        categoryService.deleteCategory(userId, id);
        return ResponseEntity.ok(
                ApiResponse.success(null, "Category deleted successfully")
        );
    }
}
