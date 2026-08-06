package com.smartexpense.service.impl;

import com.smartexpense.dto.AnalyticsResponse;
import com.smartexpense.entity.Expense;
import com.smartexpense.entity.Income;
import com.smartexpense.entity.User;
import com.smartexpense.exception.ResourceNotFoundException;
import com.smartexpense.repository.ExpenseRepository;
import com.smartexpense.repository.IncomeRepository;
import com.smartexpense.repository.UserRepository;
import com.smartexpense.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public AnalyticsResponse getAnalytics(String email, int year, int month) {
        log.info("Fetching analytics for user: {} year: {} month: {}", email, year, month);
        User user = findUserByEmail(email);
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        BigDecimal totalExpense = expenseRepository.sumAmountByUserIdAndDateBetween(user.getId(), startDate, endDate);
        BigDecimal totalIncome = incomeRepository.sumAmountByUserIdAndDateBetween(user.getId(), startDate, endDate);
        BigDecimal savings = totalIncome.subtract(totalExpense);
        List<Expense> expenses = expenseRepository.findByUserIdAndDateBetween(user.getId(), startDate, endDate);
        BigDecimal highestExpense = expenses.stream()
                .map(Expense::getAmount)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        BigDecimal averageExpense = BigDecimal.ZERO;
        if (!expenses.isEmpty()) {
            BigDecimal sum = expenses.stream()
                    .map(Expense::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            averageExpense = sum.divide(BigDecimal.valueOf(expenses.size()), 2, RoundingMode.HALF_UP);
        }
        Map<String, BigDecimal> categoryWise = new LinkedHashMap<>();
        for (Expense expense : expenses) {
            String categoryName = expense.getCategory().getName();
            categoryWise.merge(categoryName, expense.getAmount(), BigDecimal::add);
        }
        return AnalyticsResponse.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .savings(savings)
                .monthlySpending(totalExpense)
                .categoryWiseSpending(categoryWise)
                .highestExpense(highestExpense)
                .averageExpense(averageExpense)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getMonthlySpending(String email, int year, int month) {
        log.info("Fetching monthly spending for user: {} year: {} month: {}", email, year, month);
        User user = findUserByEmail(email);
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        return expenseRepository.sumAmountByUserIdAndDateBetween(user.getId(), startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> getCategoryWiseSpending(String email, int year, int month) {
        log.info("Fetching category-wise spending for user: {} year: {} month: {}", email, year, month);
        User user = findUserByEmail(email);
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        List<Expense> expenses = expenseRepository.findByUserIdAndDateBetween(user.getId(), startDate, endDate);
        Map<String, BigDecimal> categorySpending = new LinkedHashMap<>();
        for (Expense expense : expenses) {
            String categoryName = expense.getCategory().getName();
            categorySpending.merge(categoryName, expense.getAmount(), BigDecimal::add);
        }
        return categorySpending;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> getIncomeVsExpense(String email, int year, int month) {
        log.info("Fetching income vs expense for user: {} year: {} month: {}", email, year, month);
        User user = findUserByEmail(email);
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        BigDecimal totalIncome = incomeRepository.sumAmountByUserIdAndDateBetween(user.getId(), startDate, endDate);
        BigDecimal totalExpense = expenseRepository.sumAmountByUserIdAndDateBetween(user.getId(), startDate, endDate);
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        result.put("income", totalIncome);
        result.put("expense", totalExpense);
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getHighestExpense(String email, int year, int month) {
        log.info("Fetching highest expense for user: {} year: {} month: {}", email, year, month);
        User user = findUserByEmail(email);
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        List<Expense> expenses = expenseRepository.findByUserIdAndDateBetween(user.getId(), startDate, endDate);
        return expenses.stream()
                .map(Expense::getAmount)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getAverageExpense(String email, int year, int month) {
        log.info("Fetching average expense for user: {} year: {} month: {}", email, year, month);
        User user = findUserByEmail(email);
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        List<Expense> expenses = expenseRepository.findByUserIdAndDateBetween(user.getId(), startDate, endDate);
        if (expenses.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(expenses.size()), 2, RoundingMode.HALF_UP);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}
