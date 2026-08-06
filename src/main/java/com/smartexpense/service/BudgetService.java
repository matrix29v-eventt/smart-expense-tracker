package com.smartexpense.service;

import com.smartexpense.dto.BudgetRequest;
import com.smartexpense.dto.BudgetResponse;

import java.util.List;

public interface BudgetService {

    BudgetResponse createBudget(String email, BudgetRequest request);

    List<BudgetResponse> getBudgetsByUser(String email);

    BudgetResponse getBudgetById(String email, Long id);

    BudgetResponse updateBudget(String email, Long id, BudgetRequest request);

    void deleteBudget(String email, Long id);

    BudgetResponse getCurrentMonthBudget(String email);

    boolean checkBudgetExceeded(String email, Long categoryId);
}
