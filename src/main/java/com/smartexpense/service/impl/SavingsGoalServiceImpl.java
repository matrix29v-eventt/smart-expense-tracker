package com.smartexpense.service.impl;

import com.smartexpense.dto.SavingsGoalRequest;
import com.smartexpense.dto.SavingsGoalResponse;
import com.smartexpense.entity.SavingsGoal;
import com.smartexpense.entity.User;
import com.smartexpense.exception.BadRequestException;
import com.smartexpense.exception.ResourceNotFoundException;
import com.smartexpense.mapper.SavingsGoalMapper;
import com.smartexpense.repository.SavingsGoalRepository;
import com.smartexpense.repository.UserRepository;
import com.smartexpense.service.SavingsGoalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SavingsGoalServiceImpl implements SavingsGoalService {

    private final SavingsGoalRepository savingsGoalRepository;
    private final UserRepository userRepository;
    private final SavingsGoalMapper savingsGoalMapper;

    @Override
    @Transactional
    public SavingsGoalResponse createSavingsGoal(String email, SavingsGoalRequest request) {
        log.info("Creating savings goal for user: {}", email);
        User user = findUserByEmail(email);
        SavingsGoal goal = SavingsGoal.builder()
                .goalName(request.getGoalName())
                .description(request.getDescription())
                .targetAmount(request.getTargetAmount())
                .currentAmount(BigDecimal.ZERO)
                .deadline(request.getDeadline())
                .status(SavingsGoal.GoalStatus.IN_PROGRESS)
                .user(user)
                .build();
        goal = savingsGoalRepository.save(goal);
        log.info("Savings goal created successfully with id: {}", goal.getId());
        return savingsGoalMapper.toSavingsGoalResponse(goal);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SavingsGoalResponse> getSavingsGoalsByUser(String email) {
        log.info("Fetching savings goals for user: {}", email);
        User user = findUserByEmail(email);
        return savingsGoalRepository.findByUserId(user.getId()).stream()
                .map(savingsGoalMapper::toSavingsGoalResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SavingsGoalResponse getSavingsGoalById(String email, Long id) {
        log.info("Fetching savings goal {} for user: {}", id, email);
        User user = findUserByEmail(email);
        SavingsGoal goal = savingsGoalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Savings goal not found with id: " + id));
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Savings goal does not belong to user");
        }
        return savingsGoalMapper.toSavingsGoalResponse(goal);
    }

    @Override
    @Transactional
    public SavingsGoalResponse updateSavingsGoal(String email, Long id, SavingsGoalRequest request) {
        log.info("Updating savings goal {} for user: {}", id, email);
        User user = findUserByEmail(email);
        SavingsGoal goal = savingsGoalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Savings goal not found with id: " + id));
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Savings goal does not belong to user");
        }
        goal.setGoalName(request.getGoalName());
        goal.setDescription(request.getDescription());
        goal.setTargetAmount(request.getTargetAmount());
        goal.setDeadline(request.getDeadline());
        goal = savingsGoalRepository.save(goal);
        log.info("Savings goal updated successfully with id: {}", id);
        return savingsGoalMapper.toSavingsGoalResponse(goal);
    }

    @Override
    @Transactional
    public void deleteSavingsGoal(String email, Long id) {
        log.info("Deleting savings goal {} for user: {}", id, email);
        User user = findUserByEmail(email);
        SavingsGoal goal = savingsGoalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Savings goal not found with id: " + id));
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Savings goal does not belong to user");
        }
        savingsGoalRepository.deleteById(id);
        log.info("Savings goal deleted successfully with id: {}", id);
    }

    @Override
    @Transactional
    public SavingsGoalResponse addToSavingsGoal(String email, Long id, BigDecimal amount) {
        log.info("Adding {} to savings goal {} for user: {}", amount, id, email);
        User user = findUserByEmail(email);
        SavingsGoal goal = savingsGoalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Savings goal not found with id: " + id));
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Savings goal does not belong to user");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Amount must be positive");
        }
        goal.setCurrentAmount(goal.getCurrentAmount().add(amount));
        if (goal.isCompleted()) {
            goal.setStatus(SavingsGoal.GoalStatus.COMPLETED);
        }
        goal = savingsGoalRepository.save(goal);
        log.info("Amount added successfully to savings goal: {}", id);
        return savingsGoalMapper.toSavingsGoalResponse(goal);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}
