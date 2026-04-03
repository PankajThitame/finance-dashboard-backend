package com.example.finance.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardSummaryResponse {
    private Double totalIncome;
    private Double totalExpenses;
    private Double netBalance;
    private Map<String, Double> categoryWiseIncome;
    private Map<String, Double> categoryWiseExpenses;
    private Map<Integer, Double> monthlyIncome;
    private Map<Integer, Double> monthlyExpenses;
    private List<RecordResponse> recentTransactions;
}
