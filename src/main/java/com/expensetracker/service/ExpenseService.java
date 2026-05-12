package com.expensetracker.service;

import com.expensetracker.dto.request.ExpenseRequest;
import com.expensetracker.dto.response.ExpenseResponse;
import com.expensetracker.dto.response.PagedResponse;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.Expense;
import com.expensetracker.entity.User;
import com.expensetracker.exception.BusinessException;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;

    /**
     * Add a new expense.
     * Rule 1: Category must belong to the same user (return 400, not 404).
     */
    @Transactional
    public ExpenseResponse createExpense(Long userId, ExpenseRequest request) {
        User user = userService.findUserOrThrow(userId);
        Category category = verifyCategoryOwnership(userId, request.getCategoryId());

        Expense expense = Expense.builder()
                .user(user)
                .category(category)
                .amount(request.getAmount())
                .description(request.getDescription())
                .expenseDate(request.getExpenseDate())
                .build();

        Expense saved = expenseRepository.save(expense);
        return mapToResponse(saved);
    }

    /**
     * List expenses with pagination and sorting.
     * Defaults: page=0, size=10, sortBy=date, direction=desc
     */
    @Transactional(readOnly = true)
    public PagedResponse<ExpenseResponse> getExpenses(Long userId, int page, int size,
                                                       String sortBy, String direction) {
        userService.findUserOrThrow(userId);

        String sortField = mapSortField(sortBy);
        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Expense> expensePage = expenseRepository.findAllByUserId(userId, pageable);

        List<ExpenseResponse> content = expensePage.getContent()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PagedResponse.<ExpenseResponse>builder()
                .content(content)
                .page(expensePage.getNumber())
                .size(expensePage.getSize())
                .totalElements(expensePage.getTotalElements())
                .totalPages(expensePage.getTotalPages())
                .build();
    }

    /**
     * Get a specific expense by ID.
     */
    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(Long userId, Long expenseId) {
        userService.findUserOrThrow(userId);
        Expense expense = expenseRepository.findByIdAndUserId(expenseId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", expenseId));
        return mapToResponse(expense);
    }

    /**
     * Update an expense.
     * Rule 1: New category must also belong to the same user.
     */
    @Transactional
    public ExpenseResponse updateExpense(Long userId, Long expenseId, ExpenseRequest request) {
        userService.findUserOrThrow(userId);

        Expense expense = expenseRepository.findByIdAndUserId(expenseId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", expenseId));

        Category category = verifyCategoryOwnership(userId, request.getCategoryId());

        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setCategory(category);

        Expense updated = expenseRepository.save(expense);
        return mapToResponse(updated);
    }

    /**
     * Delete an expense.
     */
    @Transactional
    public void deleteExpense(Long userId, Long expenseId) {
        userService.findUserOrThrow(userId);
        Expense expense = expenseRepository.findByIdAndUserId(expenseId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", expenseId));
        expenseRepository.delete(expense);
    }

    /**
     * Search expenses with optional filters using custom @Query.
     * All parameters are optional and can be combined.
     */
    @Transactional(readOnly = true)
    public PagedResponse<ExpenseResponse> searchExpenses(Long userId, Long categoryId,
                                                          LocalDate startDate, LocalDate endDate,
                                                          BigDecimal minAmount, BigDecimal maxAmount,
                                                          int page, int size,
                                                          String sortBy, String direction) {
        userService.findUserOrThrow(userId);

        String sortField = mapSortField(sortBy);
        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Expense> expensePage = expenseRepository.searchExpenses(
                userId, categoryId, startDate, endDate, minAmount, maxAmount, pageable
        );

        List<ExpenseResponse> content = new ArrayList<>();
        for (Expense expense : expensePage.getContent()) {
            content.add(mapToResponse(expense));
        }

        return PagedResponse.<ExpenseResponse>builder()
                .content(content)
                .page(expensePage.getNumber())
                .size(expensePage.getSize())
                .totalElements(expensePage.getTotalElements())
                .totalPages(expensePage.getTotalPages())
                .build();
    }

    /**
     * Rule 1 — Category Ownership Check.
     * Verifies that the categoryId belongs to the given userId.
     * Returns 400 Bad Request (not 404) if category belongs to a different user.
     */
    private Category verifyCategoryOwnership(Long userId, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", categoryId));

        if (!category.getUser().getId().equals(userId)) {
            throw new BusinessException(
                    "Category with id " + categoryId + " does not belong to user with id " + userId
            );
        }
        return category;
    }

    /**
     * Maps sortBy parameter to the actual entity field name.
     */
    private String mapSortField(String sortBy) {
        if ("amount".equalsIgnoreCase(sortBy)) {
            return "amount";
        }
        return "expenseDate"; // default sort field
    }

    private ExpenseResponse mapToResponse(Expense expense) {
        return ExpenseResponse.builder()
                .id(expense.getId())
                .amount(expense.getAmount())
                .description(expense.getDescription())
                .expenseDate(expense.getExpenseDate())
                .categoryId(expense.getCategory().getId())
                .categoryName(expense.getCategory().getName())
                .createdAt(expense.getCreatedAt())
                .build();
    }
}
