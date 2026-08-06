package com.smartexpense.service;

import com.smartexpense.dto.SavingsGoalRequest;
import com.smartexpense.dto.SavingsGoalResponse;

import java.math.BigDecimal;
import java.util.List;

public interface SavingsGoalService {

    SavingsGoalResponse createSavingsGoal(String email, SavingsGoalRequest request);

    List<SavingsGoalResponse> getSavingsGoalsByUser(String email);

    SavingsGoalResponse getSavingsGoalById(String email, Long id);

    SavingsGoalResponse updateSavingsGoal(String email, Long id, SavingsGoalRequest request);

    void deleteSavingsGoal(String email, Long id);

    SavingsGoalResponse addToSavingsGoal(String email, Long id, BigDecimal amount);
}
