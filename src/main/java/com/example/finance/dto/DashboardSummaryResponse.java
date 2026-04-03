package com.example.finance.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Comprehensive response object for the main dashboard display.
 * Includes aggregated calculations and trends.
 */
@Data
@Builder
public class DashboardSummaryResponse {
    private Double totalIncome;
    private Double totalExpenses;
    private Double netBalance;

    // Map of Category Name -> Total Amount
    private Map<String, Double> categoryWiseIncome;
    private Map<String, Double> categoryWiseExpenses;

    // Map of Month Index (1-12) -> Total Amount
    private Map<Integer, Double> monthlyIncome;
    private Map<Integer, Double> monthlyExpenses;

    // List of the 5 most recent transactions
    private List<RecordResponse> recentTransactions;
}
