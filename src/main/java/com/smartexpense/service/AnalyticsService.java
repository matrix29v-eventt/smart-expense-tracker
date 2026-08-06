package com.smartexpense.service;

import com.smartexpense.dto.AnalyticsResponse;

import java.math.BigDecimal;
import java.util.Map;

public interface AnalyticsService {

    AnalyticsResponse getAnalytics(String email, int year, int month);

    BigDecimal getMonthlySpending(String email, int year, int month);

    Map<String, BigDecimal> getCategoryWiseSpending(String email, int year, int month);

    Map<String, BigDecimal> getIncomeVsExpense(String email, int year, int month);

    BigDecimal getHighestExpense(String email, int year, int month);

    BigDecimal getAverageExpense(String email, int year, int month);
}
