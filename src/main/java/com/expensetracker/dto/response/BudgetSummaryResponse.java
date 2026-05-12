package com.expensetracker.dto.response;

import com.expensetracker.enums.BudgetStatus;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BudgetSummaryResponse {
    private Long categoryId;
    private String categoryName;
    private BigDecimal monthlyBudget;
    private BigDecimal totalSpent;
    private BigDecimal remainingBudget;
    private BudgetStatus status;
}
