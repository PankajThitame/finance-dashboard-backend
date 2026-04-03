package com.example.finance.controller;

import com.example.finance.dto.DashboardSummaryResponse;
import com.example.finance.dto.RecordResponse;
import com.example.finance.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controller for dashboard analytics and financial trends.
 * Accessible to ANALYST and ADMIN roles.
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Endpoints for dashboard analytics")
@PreAuthorize("hasAnyAuthority('VIEWER', 'ANALYST', 'ADMIN')")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Returns a full summary: Income vs Expense, Category breakdown, and Monthly
     * trends.
     */
    @Operation(summary = "Get Full Dashboard Summary")
    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getSummary(
            @RequestParam(required = false) Integer year,
            Authentication authentication) {
        if (year == null)
            year = LocalDate.now().getYear();
        return ResponseEntity.ok(dashboardService.getSummary(authentication.getName(), year));
    }

    @Operation(summary = "Get Category-wise Summary")
    @GetMapping("/category-summary")
    public ResponseEntity<Map<String, Map<String, Double>>> getCategorySummary(Authentication authentication) {
        return ResponseEntity.ok(dashboardService.getCategorySummary(authentication.getName()));
    }

    @Operation(summary = "Get Monthly Trends")
    @GetMapping("/monthly-trends")
    public ResponseEntity<Map<String, Map<Integer, Double>>> getMonthlyTrends(
            @RequestParam(required = false) Integer year,
            Authentication authentication) {
        if (year == null)
            year = LocalDate.now().getYear();
        return ResponseEntity.ok(dashboardService.getMonthlyTrends(authentication.getName(), year));
    }

    @Operation(summary = "Get Recent Transactions")
    @GetMapping("/recent")
    public ResponseEntity<List<RecordResponse>> getRecentTransactions(Authentication authentication) {
        return ResponseEntity.ok(dashboardService.getRecentTransactions(authentication.getName()));
    }
}
