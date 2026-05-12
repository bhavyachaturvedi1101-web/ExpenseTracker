package com.expensetracker.service;

import com.expensetracker.dto.request.CategoryRequest;
import com.expensetracker.dto.response.CategoryResponse;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.User;
import com.expensetracker.exception.BusinessException;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;
    private final UserService userService;

    /**
     * Create a new category for a user.
     * Category names must be unique per user (case-insensitive).
     */
    @Transactional
    public CategoryResponse createCategory(Long userId, CategoryRequest request) {
        User user = userService.findUserOrThrow(userId);

        if (categoryRepository.existsByUserIdAndNameIgnoreCase(userId, request.getName())) {
            throw new BusinessException("Category '" + request.getName() + "' already exists for this user");
        }

        Category category = Category.builder()
                .user(user)
                .name(request.getName())
                .monthlyBudget(request.getMonthlyBudget())
                .build();

        Category saved = categoryRepository.save(category);
        return mapToResponse(saved);
    }

    /**
     * List all categories for a user.
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories(Long userId) {
        userService.findUserOrThrow(userId);
        return categoryRepository.findAllByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Update a category's name and/or monthly budget.
     */
    @Transactional
    public CategoryResponse updateCategory(Long userId, Long categoryId, CategoryRequest request) {
        userService.findUserOrThrow(userId);

        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", categoryId));

        // Check name uniqueness if name is being changed
        if (!category.getName().equalsIgnoreCase(request.getName())
                && categoryRepository.existsByUserIdAndNameIgnoreCase(userId, request.getName())) {
            throw new BusinessException("Category '" + request.getName() + "' already exists for this user");
        }

        category.setName(request.getName());
        category.setMonthlyBudget(request.getMonthlyBudget());

        Category updated = categoryRepository.save(category);
        return mapToResponse(updated);
    }

    /**
     * Delete a category — only if it has zero associated expenses (Rule 2: Cascade Delete Protection).
     * DO NOT use CascadeType.ALL or orphanRemoval.
     */
    @Transactional
    public void deleteCategory(Long userId, Long categoryId) {
        userService.findUserOrThrow(userId);

        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", categoryId));

        long expenseCount = expenseRepository.countByCategoryId(categoryId);
        if (expenseCount > 0) {
            throw new BusinessException(
                    "Cannot delete category: it has " + expenseCount + " associated expenses."
            );
        }

        categoryRepository.delete(category);
    }

    private CategoryResponse mapToResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .monthlyBudget(category.getMonthlyBudget())
                .build();
    }
}
