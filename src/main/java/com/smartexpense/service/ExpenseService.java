package com.smartexpense.service;

import com.smartexpense.dto.ExpenseRequest;
import com.smartexpense.dto.ExpenseResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface ExpenseService {

    ExpenseResponse createExpense(String email, ExpenseRequest request);

    Page<ExpenseResponse> getExpensesByUser(String email, Pageable pageable);

    ExpenseResponse getExpenseById(String email, Long id);

    ExpenseResponse updateExpense(String email, Long id, ExpenseRequest request);

    void deleteExpense(String email, Long id);

    Page<ExpenseResponse> getExpensesByDateRange(String email, LocalDate start, LocalDate end, Pageable pageable);

    Page<ExpenseResponse> getExpensesByCategory(String email, Long categoryId, Pageable pageable);

    Page<ExpenseResponse> searchExpenses(String email, String keyword, Pageable pageable);
}
