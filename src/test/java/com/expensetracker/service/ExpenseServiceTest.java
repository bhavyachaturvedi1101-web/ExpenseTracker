package com.expensetracker.service;

import com.expensetracker.dto.request.ExpenseRequest;
import com.expensetracker.dto.response.ExpenseResponse;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.Expense;
import com.expensetracker.entity.User;
import com.expensetracker.exception.BusinessException;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit test for ExpenseService.createExpense() method.
 * Tests actual business logic — not just that no exception is thrown.
 */
@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @InjectMocks
    private ExpenseService expenseService;

    @BeforeEach
    void setUp() {
        expenseService = new ExpenseService(expenseRepository, categoryRepository, userService);
    }

    /**
     * Happy path: expense is created successfully when the category belongs to the user.
     */
    @Test
    @DisplayName("createExpense - success when category belongs to user")
    void createExpense_Success_WhenCategoryBelongsToUser() {
        // Arrange
        Long userId = 1L;
        Long categoryId = 10L;

        User user = User.builder()
                .id(userId)
                .name("John Doe")
                .email("john@example.com")
                .build();

        Category category = Category.builder()
                .id(categoryId)
                .user(user)
                .name("Food")
                .build();

        ExpenseRequest request = ExpenseRequest.builder()
                .amount(new BigDecimal("150.00"))
                .description("Dinner at restaurant")
                .expenseDate(LocalDate.now())
                .categoryId(categoryId)
                .build();

        Expense savedExpense = Expense.builder()
                .id(100L)
                .user(user)
                .category(category)
                .amount(request.getAmount())
                .description(request.getDescription())
                .expenseDate(request.getExpenseDate())
                .createdAt(LocalDateTime.now())
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(expenseRepository.save(any(Expense.class))).thenReturn(savedExpense);

        // Act
        ExpenseResponse result = expenseService.createExpense(userId, request);

        // Assert
        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(new BigDecimal("150.00"), result.getAmount());
        assertEquals("Dinner at restaurant", result.getDescription());
        assertEquals("Food", result.getCategoryName());

        // Verify that save was actually called
        verify(expenseRepository).save(any(Expense.class));
        verify(userRepository).findById(userId);
        verify(categoryRepository).findById(categoryId);
    }

    /**
     * Failure path: BusinessException is thrown when the category belongs to a different user.
     */
    @Test
    @DisplayName("createExpense - throws BusinessException when category belongs to different user")
    void createExpense_ThrowsBusinessException_WhenCategoryBelongsToDifferentUser() {
        // Arrange
        Long userId = 1L;
        Long otherUserId = 2L;
        Long categoryId = 10L;

        User requestUser = User.builder()
                .id(userId)
                .name("John Doe")
                .email("john@example.com")
                .build();

        User otherUser = User.builder()
                .id(otherUserId)
                .name("Jane Smith")
                .email("jane@example.com")
                .build();

        Category categoryOfOtherUser = Category.builder()
                .id(categoryId)
                .user(otherUser)       // category belongs to a DIFFERENT user
                .name("Travel")
                .build();

        ExpenseRequest request = ExpenseRequest.builder()
                .amount(new BigDecimal("500.00"))
                .description("Flight tickets")
                .expenseDate(LocalDate.now())
                .categoryId(categoryId)
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(requestUser));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(categoryOfOtherUser));

        // Act & Assert
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> expenseService.createExpense(userId, request)
        );

        assertTrue(exception.getMessage().contains("does not belong to user"));

        // Verify that save was NEVER called
        verify(expenseRepository, never()).save(any(Expense.class));
    }
}
