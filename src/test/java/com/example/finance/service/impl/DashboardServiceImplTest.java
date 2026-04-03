package com.example.finance.service.impl;

import com.example.finance.dto.DashboardSummaryResponse;
import com.example.finance.dto.RecordResponse;
import com.example.finance.entity.FinancialRecord;
import com.example.finance.entity.RecordType;
import com.example.finance.entity.Role;
import com.example.finance.entity.User;
import com.example.finance.repository.FinancialRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceImplTest {

    @Mock
    private FinancialRecordRepository recordRepository;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder().id(1L).email("admin@bank.com").role(Role.ADMIN).build();
    }

    @Test
    void getSummary_CalculatesNetBalanceCorrectly() {
        when(recordRepository.getTotalByType(eq(RecordType.INCOME), any())).thenReturn(10000.0);
        when(recordRepository.getTotalByType(eq(RecordType.EXPENSE), any())).thenReturn(3000.0);

        List<Object[]> emptyCategoryList = new ArrayList<>();
        when(recordRepository.getCategoryWiseTotal(any(), any())).thenReturn(emptyCategoryList);
        when(recordRepository.getMonthlySummary(anyInt(), any(), any())).thenReturn(emptyCategoryList);

        DashboardSummaryResponse response = dashboardService.getSummary("admin@bank.com", 2026);

        assertEquals(10000.0, response.getTotalIncome());
        assertEquals(3000.0, response.getTotalExpenses());
        assertEquals(7000.0, response.getNetBalance()); // Most critical assert
    }

    @Test
    void getCategorySummary_ReturnsMappedData() {
        List<Object[]> incomeData = new ArrayList<>();
        incomeData.add(new Object[] { "Salary", 5000.0 });
        incomeData.add(new Object[] { "Bonus", 1000.0 });

        List<Object[]> expenseData = new ArrayList<>();
        expenseData.add(new Object[] { "Rent", 1500.0 });

        when(recordRepository.getCategoryWiseTotal(eq(RecordType.INCOME), any())).thenReturn(incomeData);
        when(recordRepository.getCategoryWiseTotal(eq(RecordType.EXPENSE), any())).thenReturn(expenseData);

        Map<String, Map<String, Double>> response = dashboardService.getCategorySummary("admin@bank.com");

        assertEquals(5000.0, response.get("INCOME").get("Salary"));
        assertEquals(1000.0, response.get("INCOME").get("Bonus"));
        assertEquals(1500.0, response.get("EXPENSE").get("Rent"));
    }
}
