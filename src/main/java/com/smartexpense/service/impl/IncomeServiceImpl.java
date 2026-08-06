package com.smartexpense.service.impl;

import com.smartexpense.dto.IncomeRequest;
import com.smartexpense.dto.IncomeResponse;
import com.smartexpense.entity.Income;
import com.smartexpense.entity.User;
import com.smartexpense.exception.BadRequestException;
import com.smartexpense.exception.ResourceNotFoundException;
import com.smartexpense.mapper.IncomeMapper;
import com.smartexpense.repository.IncomeRepository;
import com.smartexpense.repository.UserRepository;
import com.smartexpense.service.IncomeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class IncomeServiceImpl implements IncomeService {

    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;
    private final IncomeMapper incomeMapper;

    @Override
    @Transactional
    public IncomeResponse createIncome(String email, IncomeRequest request) {
        log.info("Creating income for user: {}", email);
        User user = findUserByEmail(email);
        Income income = Income.builder()
                .source(request.getSource())
                .description(request.getDescription())
                .amount(request.getAmount())
                .date(request.getDate())
                .type(Income.IncomeType.valueOf(request.getType()))
                .user(user)
                .build();
        income = incomeRepository.save(income);
        log.info("Income created successfully with id: {}", income.getId());
        return incomeMapper.toIncomeResponse(income);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IncomeResponse> getIncomesByUser(String email, Pageable pageable) {
        log.info("Fetching incomes for user: {}", email);
        User user = findUserByEmail(email);
        Page<Income> incomes = incomeRepository.findByUserId(user.getId(), pageable);
        return incomes.map(incomeMapper::toIncomeResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public IncomeResponse getIncomeById(String email, Long id) {
        log.info("Fetching income {} for user: {}", id, email);
        User user = findUserByEmail(email);
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income not found with id: " + id));
        if (!income.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Income does not belong to user");
        }
        return incomeMapper.toIncomeResponse(income);
    }

    @Override
    @Transactional
    public IncomeResponse updateIncome(String email, Long id, IncomeRequest request) {
        log.info("Updating income {} for user: {}", id, email);
        User user = findUserByEmail(email);
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income not found with id: " + id));
        if (!income.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Income does not belong to user");
        }
        income.setSource(request.getSource());
        income.setDescription(request.getDescription());
        income.setAmount(request.getAmount());
        income.setDate(request.getDate());
        income.setType(Income.IncomeType.valueOf(request.getType()));
        income = incomeRepository.save(income);
        log.info("Income updated successfully with id: {}", id);
        return incomeMapper.toIncomeResponse(income);
    }

    @Override
    @Transactional
    public void deleteIncome(String email, Long id) {
        log.info("Deleting income {} for user: {}", id, email);
        User user = findUserByEmail(email);
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income not found with id: " + id));
        if (!income.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Income does not belong to user");
        }
        incomeRepository.deleteById(id);
        log.info("Income deleted successfully with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncomeResponse> getIncomesByDateRange(String email, LocalDate start, LocalDate end) {
        log.info("Fetching incomes for user: {} between {} and {}", email, start, end);
        User user = findUserByEmail(email);
        List<Income> incomes = incomeRepository.findByUserIdAndDateBetween(user.getId(), start, end);
        return incomes.stream()
                .map(incomeMapper::toIncomeResponse)
                .collect(Collectors.toList());
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}
