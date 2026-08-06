package com.smartexpense.controller;

import com.smartexpense.dto.ApiResponse;
import com.smartexpense.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Analytics and reporting APIs")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping
    @Operation(summary = "Get analytics overview", description = "Get comprehensive analytics for a specific month and year")
    public ResponseEntity<ApiResponse> getAnalytics(Authentication authentication, @RequestParam int year, @RequestParam int month) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Analytics retrieved successfully")
                .data(analyticsService.getAnalytics(authentication.getName(), year, month))
                .build());
    }

    @GetMapping("/monthly")
    @Operation(summary = "Get monthly spending", description = "Get monthly spending summary for a specific month and year")
    public ResponseEntity<ApiResponse> getMonthlySpending(Authentication authentication, @RequestParam int year, @RequestParam int month) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Monthly spending retrieved successfully")
                .data(analyticsService.getMonthlySpending(authentication.getName(), year, month))
                .build());
    }

    @GetMapping("/category-wise")
    @Operation(summary = "Get category-wise spending", description = "Get spending breakdown by category for a specific month and year")
    public ResponseEntity<ApiResponse> getCategoryWiseSpending(Authentication authentication, @RequestParam int year, @RequestParam int month) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Category-wise spending retrieved successfully")
                .data(analyticsService.getCategoryWiseSpending(authentication.getName(), year, month))
                .build());
    }

    @GetMapping("/income-vs-expense")
    @Operation(summary = "Get income vs expense comparison", description = "Get income vs expense comparison for a specific month and year")
    public ResponseEntity<ApiResponse> getIncomeVsExpense(Authentication authentication, @RequestParam int year, @RequestParam int month) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Income vs expense data retrieved successfully")
                .data(analyticsService.getIncomeVsExpense(authentication.getName(), year, month))
                .build());
    }
}
