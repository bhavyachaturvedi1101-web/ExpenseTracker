package com.expensetracker.service;

import com.expensetracker.dto.response.BudgetSummaryResponse;
import com.expensetracker.entity.Category;
import com.expensetracker.enums.BudgetStatus;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SummaryService {

    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;
    private final UserService userService;

    /**
     * Monthly budget summary for each category.
     * Rule 3: Only counts expenses from 1st of current month up to today.
     * TRICKY RULE: Month boundary is applied INSIDE the JPQL query,
     * not by fetching all records and filtering in Java.
     */
    @Transactional(readOnly = true)
    public List<BudgetSummaryResponse> getMonthlySummary(Long userId) {
        userService.findUserOrThrow(userId);

        LocalDate today = LocalDate.now();
        LocalDate startOfMonth = today.withDayOfMonth(1);

        List<Category> categories = categoryRepository.findAllByUserId(userId);
        List<BudgetSummaryResponse> summaries = new ArrayList<>();
        for (Category category : categories) {
            summaries.add(buildSummary(category, startOfMonth, today));
        }
        return summaries;
    }

    private BudgetSummaryResponse buildSummary(Category category, LocalDate startOfMonth, LocalDate today) {
        // Sum is computed INSIDE JPQL — see ExpenseRepository.sumExpensesByCategoryInMonth
        BigDecimal totalSpent = expenseRepository.sumExpensesByCategoryInMonth(
                category.getId(), startOfMonth, today
        );

        BigDecimal monthlyBudget = category.getMonthlyBudget();
        BudgetStatus status;
        BigDecimal remainingBudget = null;

        if (monthlyBudget == null) {
            status = BudgetStatus.NO_BUDGET;
        } else {
            remainingBudget = monthlyBudget.subtract(totalSpent);

            // Determine status based on spending percentage
            BigDecimal eightyPercent = monthlyBudget
                    .multiply(BigDecimal.valueOf(0.8));

            if (totalSpent.compareTo(monthlyBudget) > 0) {
                status = BudgetStatus.OVER_BUDGET;
            } else if (totalSpent.compareTo(eightyPercent) >= 0) {
                status = BudgetStatus.WARNING;
            } else {
                status = BudgetStatus.UNDER_BUDGET;
            }
        }

        return BudgetSummaryResponse.builder()
                .categoryId(category.getId())
                .categoryName(category.getName())
                .monthlyBudget(monthlyBudget)
                .totalSpent(totalSpent)
                .remainingBudget(remainingBudget)
                .status(status)
                .build();
    }
}
