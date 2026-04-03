package com.example.finance.service.impl;

import com.example.finance.dto.DashboardSummaryResponse;
import com.example.finance.dto.RecordResponse;
import com.example.finance.entity.FinancialRecord;
import com.example.finance.entity.RecordType;
import com.example.finance.entity.Role;
import com.example.finance.entity.User;
import com.example.finance.exception.ResourceNotFoundException;
import com.example.finance.repository.FinancialRecordRepository;
import com.example.finance.repository.UserRepository;
import com.example.finance.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    /**
     * Data Ownership: Logic to decide whether to filter data by userId.
     * Admin sees everything (null filter), others see only their own data.
     */
    private Long determineUserIdFilter(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return (user.getRole() == Role.ADMIN) ? null : user.getId();
    }

    /**
     * Aggregates all financial data for the dashboard summary.
     * Uses optimized repository queries to fetch sums and groupings.
     */
    @Override
    public DashboardSummaryResponse getSummary(String userEmail, int year) {
        Long userId = determineUserIdFilter(userEmail);

        Double totalIncome = recordRepository.getTotalByType(RecordType.INCOME, userId);
        Double totalExpenses = recordRepository.getTotalByType(RecordType.EXPENSE, userId);

        totalIncome = totalIncome != null ? totalIncome : 0.0;
        totalExpenses = totalExpenses != null ? totalExpenses : 0.0;

        return DashboardSummaryResponse.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(totalIncome - totalExpenses)
                .categoryWiseIncome(mapResult(recordRepository.getCategoryWiseTotal(RecordType.INCOME, userId)))
                .categoryWiseExpenses(mapResult(recordRepository.getCategoryWiseTotal(RecordType.EXPENSE, userId)))
                .monthlyIncome(mapMonthlyResult(recordRepository.getMonthlySummary(year, RecordType.INCOME, userId)))
                .monthlyExpenses(mapMonthlyResult(recordRepository.getMonthlySummary(year, RecordType.EXPENSE, userId)))
                .recentTransactions(getRecentTransactions(userEmail))
                .build();
    }

    @Override
    public Map<String, Map<String, Double>> getCategorySummary(String userEmail) {
        Long userId = determineUserIdFilter(userEmail);
        Map<String, Map<String, Double>> summary = new HashMap<>();
        summary.put("INCOME", mapResult(recordRepository.getCategoryWiseTotal(RecordType.INCOME, userId)));
        summary.put("EXPENSE", mapResult(recordRepository.getCategoryWiseTotal(RecordType.EXPENSE, userId)));
        return summary;
    }

    @Override
    public Map<String, Map<Integer, Double>> getMonthlyTrends(String userEmail, int year) {
        Long userId = determineUserIdFilter(userEmail);
        Map<String, Map<Integer, Double>> trends = new HashMap<>();
        trends.put("INCOME", mapMonthlyResult(recordRepository.getMonthlySummary(year, RecordType.INCOME, userId)));
        trends.put("EXPENSE", mapMonthlyResult(recordRepository.getMonthlySummary(year, RecordType.EXPENSE, userId)));
        return trends;
    }

    @Override
    public List<RecordResponse> getRecentTransactions(String userEmail) {
        Long userId = determineUserIdFilter(userEmail);
        return recordRepository.findTop5ByDeletedFalseAndUserIdOrderByDateDesc(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Map<String, Double> mapResult(List<Object[]> queryResult) {
        Map<String, Double> result = new HashMap<>();
        for (Object[] row : queryResult) {
            result.put((String) row[0], ((Number) row[1]).doubleValue());
        }
        return result;
    }

    private Map<Integer, Double> mapMonthlyResult(List<Object[]> queryResult) {
        Map<Integer, Double> result = new HashMap<>();
        for (Object[] row : queryResult) {
            result.put(((Number) row[0]).intValue(), ((Number) row[1]).doubleValue());
        }
        return result;
    }

    private RecordResponse mapToResponse(FinancialRecord record) {
        return RecordResponse.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType())
                .category(record.getCategory())
                .date(record.getDate())
                .notes(record.getNotes())
                .userId(record.getUser().getId())
                .build();
    }
}
