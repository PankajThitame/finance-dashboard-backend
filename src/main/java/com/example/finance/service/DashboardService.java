package com.example.finance.service;

import com.example.finance.dto.DashboardSummaryResponse;
import com.example.finance.dto.RecordResponse;

import java.util.List;
import java.util.Map;

public interface DashboardService {
    DashboardSummaryResponse getSummary(String userEmail, int year);

    Map<String, Map<String, Double>> getCategorySummary(String userEmail);

    Map<String, Map<Integer, Double>> getMonthlyTrends(String userEmail, int year);

    List<RecordResponse> getRecentTransactions(String userEmail);
}
