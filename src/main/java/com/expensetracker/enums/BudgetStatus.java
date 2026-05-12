package com.expensetracker.enums;

/**
 * Budget status values for monthly budget summary.
 */
public enum BudgetStatus {
    NO_BUDGET,      // No monthly budget has been set for this category
    UNDER_BUDGET,   // Spent < 80% of monthly budget
    WARNING,        // Spent >= 80% but still within budget
    OVER_BUDGET     // Spent > monthly budget
}
