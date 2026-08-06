package com.smartexpense.service.impl;

import com.smartexpense.dto.ExpenseRequest;
import com.smartexpense.dto.ExpenseResponse;
import com.smartexpense.entity.Category;
import com.smartexpense.entity.Expense;
import com.smartexpense.entity.User;
import com.smartexpense.exception.BadRequestException;
import com.smartexpense.exception.ResourceNotFoundException;
import com.smartexpense.mapper.ExpenseMapper;
import com.smartexpense.repository.CategoryRepository;
import com.smartexpense.repository.ExpenseRepository;
import com.smartexpense.repository.UserRepository;
import com.smartexpense.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ExpenseMapper expenseMapper;

    @Override
    @Transactional
    public ExpenseResponse createExpense(String email, ExpenseRequest request) {
        log.info("Creating expense for user: {}", email);
        User user = findUserByEmail(email);
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));
        Expense expense = Expense.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .amount(request.getAmount())
                .date(request.getDate())
                .paymentMethod(Expense.PaymentMethod.valueOf(request.getPaymentMethod()))
                .reference(request.getReference())
                .user(user)
                .category(category)
                .build();
        expense = expenseRepository.save(expense);
        log.info("Expense created successfully with id: {}", expense.getId());
        return expenseMapper.toExpenseResponse(expense);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseResponse> getExpensesByUser(String email, Pageable pageable) {
        log.info("Fetching expenses for user: {}", email);
        User user = findUserByEmail(email);
        Page<Expense> expenses = expenseRepository.findByUserId(user.getId(), pageable);
        return expenses.map(expenseMapper::toExpenseResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(String email, Long id) {
        log.info("Fetching expense {} for user: {}", id, email);
        User user = findUserByEmail(email);
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Expense does not belong to user");
        }
        return expenseMapper.toExpenseResponse(expense);
    }

    @Override
    @Transactional
    public ExpenseResponse updateExpense(String email, Long id, ExpenseRequest request) {
        log.info("Updating expense {} for user: {}", id, email);
        User user = findUserByEmail(email);
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Expense does not belong to user");
        }
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));
        expense.setTitle(request.getTitle());
        expense.setDescription(request.getDescription());
        expense.setAmount(request.getAmount());
        expense.setDate(request.getDate());
        expense.setPaymentMethod(Expense.PaymentMethod.valueOf(request.getPaymentMethod()));
        expense.setReference(request.getReference());
        expense.setCategory(category);
        expense = expenseRepository.save(expense);
        log.info("Expense updated successfully with id: {}", id);
        return expenseMapper.toExpenseResponse(expense);
    }

    @Override
    @Transactional
    public void deleteExpense(String email, Long id) {
        log.info("Deleting expense {} for user: {}", id, email);
        User user = findUserByEmail(email);
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Expense does not belong to user");
        }
        expenseRepository.deleteById(id);
        log.info("Expense deleted successfully with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseResponse> getExpensesByDateRange(String email, LocalDate start, LocalDate end, Pageable pageable) {
        log.info("Fetching expenses for user: {} between {} and {}", email, start, end);
        User user = findUserByEmail(email);
        Page<Expense> expenses = expenseRepository.findByUserIdAndDateBetween(user.getId(), start, end, pageable);
        return expenses.map(expenseMapper::toExpenseResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseResponse> getExpensesByCategory(String email, Long categoryId, Pageable pageable) {
        log.info("Fetching expenses for user: {} and category: {}", email, categoryId);
        User user = findUserByEmail(email);
        Page<Expense> expenses = expenseRepository.findByUserIdAndCategoryId(user.getId(), categoryId, pageable);
        return expenses.map(expenseMapper::toExpenseResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseResponse> searchExpenses(String email, String keyword, Pageable pageable) {
        log.info("Searching expenses for user: {} with keyword: {}", email, keyword);
        User user = findUserByEmail(email);
        Page<Expense> expenses = expenseRepository.findByUserIdAndTitleContainingIgnoreCase(user.getId(), keyword, pageable);
        return expenses.map(expenseMapper::toExpenseResponse);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}
