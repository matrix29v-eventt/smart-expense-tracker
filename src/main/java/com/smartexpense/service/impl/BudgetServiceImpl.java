package com.smartexpense.service.impl;

import com.smartexpense.dto.BudgetRequest;
import com.smartexpense.dto.BudgetResponse;
import com.smartexpense.entity.Budget;
import com.smartexpense.entity.Category;
import com.smartexpense.entity.User;
import com.smartexpense.exception.BadRequestException;
import com.smartexpense.exception.ResourceNotFoundException;
import com.smartexpense.mapper.BudgetMapper;
import com.smartexpense.repository.BudgetRepository;
import com.smartexpense.repository.CategoryRepository;
import com.smartexpense.repository.UserRepository;
import com.smartexpense.service.BudgetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final BudgetMapper budgetMapper;

    @Override
    @Transactional
    @CacheEvict(value = "budgets", key = "#email")
    public BudgetResponse createBudget(String email, BudgetRequest request) {
        log.info("Creating budget for user: {}", email);
        User user = findUserByEmail(email);
        YearMonth month = YearMonth.parse(request.getMonth());
        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));
        }
        Budget budget = Budget.builder()
                .month(month)
                .limitAmount(request.getLimitAmount())
                .spentAmount(BigDecimal.ZERO)
                .active(true)
                .user(user)
                .category(category)
                .build();
        budget = budgetRepository.save(budget);
        log.info("Budget created successfully with id: {}", budget.getId());
        return budgetMapper.toBudgetResponse(budget);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "budgets", key = "#email")
    public List<BudgetResponse> getBudgetsByUser(String email) {
        log.info("Fetching budgets for user: {}", email);
        User user = findUserByEmail(email);
        return budgetRepository.findByUserId(user.getId()).stream()
                .map(budgetMapper::toBudgetResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetResponse getBudgetById(String email, Long id) {
        log.info("Fetching budget {} for user: {}", id, email);
        User user = findUserByEmail(email);
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + id));
        if (!budget.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Budget does not belong to user");
        }
        return budgetMapper.toBudgetResponse(budget);
    }

    @Override
    @Transactional
    @CacheEvict(value = "budgets", key = "#email")
    public BudgetResponse updateBudget(String email, Long id, BudgetRequest request) {
        log.info("Updating budget {} for user: {}", id, email);
        User user = findUserByEmail(email);
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + id));
        if (!budget.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Budget does not belong to user");
        }
        budget.setMonth(YearMonth.parse(request.getMonth()));
        budget.setLimitAmount(request.getLimitAmount());
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));
            budget.setCategory(category);
        }
        budget = budgetRepository.save(budget);
        log.info("Budget updated successfully with id: {}", id);
        return budgetMapper.toBudgetResponse(budget);
    }

    @Override
    @Transactional
    @CacheEvict(value = "budgets", key = "#email")
    public void deleteBudget(String email, Long id) {
        log.info("Deleting budget {} for user: {}", id, email);
        User user = findUserByEmail(email);
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + id));
        if (!budget.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Budget does not belong to user");
        }
        budgetRepository.deleteById(id);
        log.info("Budget deleted successfully with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetResponse getCurrentMonthBudget(String email) {
        log.info("Fetching current month budget for user: {}", email);
        User user = findUserByEmail(email);
        YearMonth currentMonth = YearMonth.now();
        Budget budget = budgetRepository.findByUserIdAndMonth(user.getId(), currentMonth).stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No budget found for current month"));
        return budgetMapper.toBudgetResponse(budget);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkBudgetExceeded(String email, Long categoryId) {
        log.info("Checking budget exceeded for user: {} and category: {}", email, categoryId);
        User user = findUserByEmail(email);
        YearMonth currentMonth = YearMonth.now();
        Budget budget = budgetRepository.findByUserIdAndCategoryIdAndMonth(user.getId(), categoryId, currentMonth)
                .orElseThrow(() -> new ResourceNotFoundException("No budget found for category: " + categoryId));
        return budget.isExceeded();
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}
